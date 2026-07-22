## Table of Contents

- [Table of Contents](#table-of-contents)
- [Project Overview](#project-overview)
  - [Car Entity](#car-entity)
  - [Event Objects](#event-objects)
- [State Modeling](#state-modeling)
  - [Generic State Machine](#generic-state-machine)
    - [Key, Value and Transitions map](#key-value-and-transitions-map)
    - [Adding a transition](#adding-a-transition)
    - [Retrieving a transition](#retrieving-a-transition)
    - [Handling a transition](#handling-a-transition)
  - [State Registration](#state-registration)
  - [Implemented Transitions](#implemented-transitions)
- [API Endpoints](#api-endpoints)
- [Project Structure](#project-structure)
- [How to Run](#how-to-run)
- [Example Usage](#example-usage)

## Project Overview

This project demonstrates the **State Design Pattern** in a Spring Boot REST API.

The domain models a car transmission behavior where each driving mode is represented as a state:

- `REVERSE`
- `STOPPED`
- `LOW_GEAR`
- `MEDIUM_GEAR`
- `HIGH_GEAR`

And can either `ACCELERATE` or `DECELERATE` to transition between states.

Instead of using large `if/else` or `switch` blocks, transitions are delegated to a **state machine** configured in Spring.

> [!IMPORTANT]
> This implementation differs from the others because of the **rich** characteristics of **Events**.
> 
> The **difference** now is that each `event can have associated parameters`, allowing the **transitions** to have access not only to a common context object, but also event parameters.  

### Car Entity

The `Car` entity stores:

- `id`
- `color`
- `brand`
- `model`
- `currentStateType`

When a car is created, it starts in `STOPPED`.

`accelerate(stateMachine, accelerateEvent)` and `decelerate(stateMachine, decelerateEvent)` delegate to a abstract `StateMachine<CarStateType, CarEventType, Car>` class, as following:

```java
public void accelerate(CarStateMachine sm, Accelerate event) {
    var nextState = sm.handle(currentStateType, event, this);
    this.currentStateType = nextState;
}
public void decelerate(CarStateMachine sm, Decelerate event) {
    var nextState = sm.handle(currentStateType, event, this);
    this.currentStateType = nextState;
}
```

### Event Objects

As already mentioned, the **Events** are now **rich objects** that can carry parameters, not enums anymore.

The events are:
```java
/**
 * Represents an event that triggers the car to accelerate.
 * 
 * @param street The street on which the car is accelerating.
 */
public record Accelerate(String street) {}

/**
 * Represents an event that triggers the car to decelerate.
 * 
 * @param streetMaxSpeed The maximum speed of the street on which the car is
 *                       decelerating.
 */
public record Decelerate(Integer streetMaxSpeed) {}
```

## State Modeling

### Generic State Machine

The core implementation lives in [`src/main/java/com/example/state_design_pattern/domain/StateMachine.java`](state-design-pattern/src/main/java/com/example/state_design_pattern/domain/StateMachine.java).

It is a generic, enum-based state machine with three type parameters:

1. `S` for state
2. `E` for event
3. `C` for context

Transitions are stored in a map keyed by `(from_state, event)` with a value `(to_state, action)`. If a transition is missing, the machine throws `InvalidTransition`.

The `action` corresponds to a `Consumer<C>`, which in this project is used for logging just for demonstration purposes.

> Note: The `Consumer<C>` is a functional interface that accepts one argument and returns no result.

<details>
<summary> Code Snippet: StateMachine.java </summary>

```java
public class StateMachine<S extends Enum<S>, E extends Enum<E>, C> {

    public record TransitionKey<S, E>(S state, E event) {}

    public record TransitionValue<S, C>(S state, Consumer<C> action) {}

    private final Map<TransitionKey<S, E>, TransitionValue<S, C>> transitions = new HashMap<>();

    public StateMachine<S, E, C> addTransition(S state, E event, S nextState, Consumer<C> action) {
        transitions.put(new TransitionKey<>(state, event),
                new TransitionValue<>(nextState, action));
        return this;
    }

    public TransitionValue<S, C> getTransition(S state, E event) {
        var transition = transitions.get(new TransitionKey<>(state, event));
        if (transition == null) {
            throw new InvalidTransition(
                    "No transition found for state: " + state + " and event: " + event);
        }
        return transition;
    }

    public S handle(S state, E event, C context) {
        var transition = getTransition(state, event);
        transition.action().accept(context);
        return transition.state();
    }
}

```

</details>

### State Registration

The car state graph is configured in [`CarStateMachineConfig`](state-design-pattern/src/main/java/com/example/state_design_pattern/configuration/CarStateMachineConfig.java).

<details>
<summary> Code Snippet: CarStateMachineConfig.java </summary>

```java
@Configuration
@Slf4j
public class CarStateMachineConfig {

    @Bean
    public StateMachine<CarStateType, CarEventType, Car> carStateMachine() {
        StateMachine<CarStateType, CarEventType, Car> sm = new StateMachine<>();

        sm = addAccelerateTransitions(sm);
        sm = addDecelerateTransitions(sm);
        sm = addEdgeCaseTransitions(sm);

        return sm;
    }

    private StateMachine<CarStateType, CarEventType, Car> addAccelerateTransitions(
            StateMachine<CarStateType, CarEventType, Car> sm) {

        return sm.addTransition(REVERSE, ACCELERATE, STOPPED, (car) -> {
            log.info("Accelerating from reverse to stopped");
        ...
    }
    
    ...
}

```

</details>


That configuration registers all valid transitions for `CarStateType` and `CarEventType` and exposes the machine as a **Spring bean**.

`CarStateType` remains the persisted state identity in the database, while `CarEventType` models the input events:

- `ACCELERATE`
- `DECELERATE`

### Implemented Transitions

Linear transition order:

`REVERSE <-> STOPPED <-> LOW_GEAR <-> MEDIUM_GEAR <-> HIGH_GEAR`

Transition rules in this implementation:

- `REVERSE`: accelerate to `STOPPED`; decelerate stays in `REVERSE`.
- `STOPPED`: accelerate to `LOW_GEAR`, decelerate to `REVERSE`.
- `LOW_GEAR`: accelerate to `MEDIUM_GEAR`, decelerate to `STOPPED`.
- `MEDIUM_GEAR`: accelerate to `HIGH_GEAR`, decelerate to `LOW_GEAR`.
- `HIGH_GEAR`: decelerate to `MEDIUM_GEAR`; accelerate stays in `HIGH_GEAR`.

## API Endpoints

Base URL (with context path): `http://localhost:8080/api`

| Method | Endpoint               | Description                          | Body                                              |
|--------|------------------------|--------------------------------------|---------------------------------------------------|
| GET    | `/car`                 | List all cars                        |                                                   |
| POST   | `/car`                 | Create a new car (starts in STOPPED) |                                                   |
| POST   | `/car/{id}/accelerate` | Move one state forward               |A string just to represent the street the car is in|
| POST   | `/car/{id}/decelerate` | Move one state backward              |A number to represent the street max speed         |

H2 Console:

- `http://localhost:8080/api/h2-console`

Swagger UI:

- `http://localhost:8080/api/swagger-ui.html`

## Project Structure

Workspace root:

```text
.
├── img/
│   ├── state-design-pattern.svg
│   └── umls.plantuml
├── state-design-pattern/
│   └── ... Spring Boot project
└── README.md
```

Main project:

```text
state-design-pattern/
├── mvnw
├── mvnw.cmd
├── pom.xml
├── src/
│   ├── main/
│   │   ├── java/com/example/state_design_pattern/
│   │   │   ├── StateDesignPatternApplication.java
│   │   │   ├── configuration/
│   │   │   │   └── CarStateMachineConfig.java # Define transitions
│   │   │   ├── controller/CarController.java
│   │   │   ├── domain/
│   │   │   │   ├── StateMachine.java # Generic state machine
│   │   │   │   └── car/
│   │   │   │       ├── events/ # Record event objects
│   │   │   │       │   ├── Accelerate.java
│   │   │   │       │   └── Decelerate.java
│   │   │   │       ├── Car.java
│   │   │   │       ├── CarStateMachine.java # Car-specific state machine
│   │   │   │       └── CarStateType.java
│   │   │   ├── dto/
│   │   │   │   ├── CarPostRequestDTO.java
│   │   │   │   └── CarResponseDTO.java
│   │   │   ├── exception/
│   │   │   │   └── InvalidTransition.java
│   │   │   ├── repository/
│   │   │   │   └── CarRepository.java
│   │   │   └── service/
│   │   │       └── CarService.java
│   │   └── resources/
│   │       ├── application.yaml
│   │       └── db/migration/
│   └── test/
└── target/
```

## How to Run

1. Open a terminal in `state-design-pattern/`.
2. Run the project:

```bash
./mvnw spring-boot:run
```

On Windows PowerShell/cmd:

```powershell
.\mvnw.cmd spring-boot:run
```

3. Access the API at `http://localhost:8080/api/car`.
4. Test endpoints with Postman/Insomnia or Swagger UI at `http://localhost:8080/api/swagger-ui.html`.

> Note:
> The app uses in-memory H2 with Flyway migrations (`V1` schema + `V2` seed data), so one car is preloaded at startup.

## Example Usage

1. List cars

```http
GET http://localhost:8080/api/car
```

2. Create a car

```http
POST http://localhost:8080/api/car
Content-Type: application/json

{
  "color": "yellow",
  "brand": "Chevrolet",
  "model": "Camaro"
}
```

3. Accelerate car `1`

```http
POST http://localhost:8080/api/car/1/accelerate
Content-Type: application/json

"Street Fighter"
```

4. Decelerate car `1`

```http
POST http://localhost:8080/api/car/1/decelerate
Content-Type: application/json

50
```
