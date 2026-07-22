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

It is a generic, enum-based state machine with two type parameters (before a enum for events where considered):

1. `S` for state (Enum)
2. `C` for context (Car in this project)

Transitions are stored in a map keyed by `(from_state, Class<event>)` with a value `(to_state, action)`. If a transition is missing, the machine throws `InvalidTransition`.

The `action` corresponds to a `BiConsumer<C, Event>`, which in this project is used for logging just for demonstration purposes.

> [!NOTE]
> The `BiConsumer<C, E>` is a functional interface that accepts two arguments and returns no result.
>
> Also Notice that the action receives a event of the same type of the associated key.  

#### Key, Value and Transitions map

```java
/**
 * A generic state machine implementation that allows for defining states,
 * events, and transitions.
 * 
 * @param <S> The type of the state, which must be an enum.
 * @param <C> The type of the context, can be any object.
 */
public class StateMachine<S extends Enum<S>, C> {

    public record TransitionKey<A, E>(A state, E event) {}

    public record TransitionValue<S, E, C>(S state, BiConsumer<C, E> action) {}

    private final Map<TransitionKey<S, Class<?>>, TransitionValue<S, Object, C>> transitions = new HashMap<>();

    // continues ...
}
```

Notice that the Map key receives a `Class<?>` for the event type, while the value receives a `Object` as the event.

But before we said that this `Object` value should be the **same type of** the `Class<?>` in the key, and the way to ensure that is by defining methods for adding and retrieving transitions that only allows this logic:

#### Adding a transition

```java
/**
 * Adds a transition to the state machine.
 * 
 * @param <E>       The type of the event.
 * @param state     The state to come from.
 * @param eventType The class of the event that triggers the transition.
 * @param nextState The state to transition to.
 * @param action    The action to execute when the transition is triggered.
 * @return this
 */
public <E> StateMachine<S, C> addTransition(S state, Class<E> eventType, S nextState,
        BiConsumer<C, E> action) {
    transitions.put(
            new TransitionKey<>(state, eventType),
            new TransitionValue<>(nextState,
                    (context, event) -> action.accept(context, eventType.cast(event))));
    return this;
}
```

**Notice** that now, we **can't add** a `transition(S, Class<E1>)->(S, E2, C)` where `E1 != E2` (We can't even call the method when is the case because of the generic method definition), ensuring that the event type in the key is the same as the event type in the value.

Also **notice** that we are **wrapping the action** in a *lambda* that casts the event to the correct type, so we can store it as an `Object` in the map, but still having `type safety and expected behavior when retrieving it.`

#### Retrieving a transition

```java
/**
 * Retrieves the {@link TransitionValue} for a given state and event.
 * 
 * @param <E>   The type of the event.
 * @param state The state to come from.
 * @param event The event that triggers the transition.
 * @return The transition value.
 * @throws InvalidTransition if no transition is found for the given state and
 *                           event.
 */
public <E> TransitionValue<S, E, C> getTransition(S state, E event) {
    var transition = transitions.get(new TransitionKey<>(state, event.getClass()));
    if (transition == null) {
        throw new InvalidTransition(
                "No transition found for state: " + state + " and event: " + event);
    }

    return new TransitionValue<>(
            transition.state(),
            (context, typedEvent) -> transition.action().accept(context, typedEvent));
}
```

#### Handling a transition

```java
/**
 * Handles the transition for a given state and event. Executes the action
 * associated with the transition and returns the next state.
 * 
 * @param state   The state to come from.
 * @param event   The event object that triggers the transition.
 * @param context The context to pass to the action.
 * @return The next state.
 */
public <E> S handle(S state, E event, C context) {
    var transition = getTransition(state, event);
    transition.action().accept(context, event);
    return transition.state();
}
```

### State Registration

The car state graph is configured in [`CarStateMachineConfig`](state-design-pattern/src/main/java/com/example/state_design_pattern/configuration/CarStateMachineConfig.java).

You can see the full code snippet below:

<details>
<summary> Code Snippet: CarStateMachineConfig.java </summary>

```java
@Configuration
@Slf4j
public class CarStateMachineConfig {

    @Bean
    CarStateMachine carStateMachine() {
        CarStateMachine sm = new CarStateMachine();

        addAccelerateTransitions(sm);
        addDecelerateTransitions(sm);
        addEdgeCaseTransitions(sm);

        return sm;
    }

    /** Action for accelerating a car */
    @Bean
    BiConsumer<Car, Accelerate> accelerateAction() {
        return (car, event) -> {
            log.info("Car " + car.getId() + " accelerating on street: " + event.street());
        };
    }

    /** Action for decelerating a car */
    @Bean
    BiConsumer<Car, Decelerate> decelerateAction() {
        return (car, event) -> {
            if (event.streetMaxSpeed() < 0)
                log.info("Negative speed ?");
            else
                log.info("Car " + car.getId() + " decelerating to max speed: "
                        + event.streetMaxSpeed());
        };
    }

    /** Action for when a car can't accelerate more */
    private BiConsumer<Car, Accelerate> cantAccelerateMore() {
        return (car, event) -> {
            log.info("Car " + car.getId() + " can't accelerate more, already in high gear");
        };
    }

    /** Action for when a car can't decelerate more */
    private BiConsumer<Car, Decelerate> cantDecelerateMore() {
        return (car, event) -> {
            log.info("Car " + car.getId() + " can't decelerate more, already in reverse");
        };
    }

    private void addAccelerateTransitions(
            CarStateMachine sm) {

        sm.addTransition(REVERSE, Accelerate.class, STOPPED, accelerateAction())
                .addTransition(STOPPED, Accelerate.class, LOW_GEAR,
                        accelerateAction())
                .addTransition(LOW_GEAR, Accelerate.class, MEDIUM_GEAR,
                        accelerateAction())
                .addTransition(MEDIUM_GEAR, Accelerate.class, HIGH_GEAR,
                        accelerateAction());
    }

    private void addDecelerateTransitions(
            CarStateMachine sm) {

        sm.addTransition(HIGH_GEAR, Decelerate.class, MEDIUM_GEAR, decelerateAction())
                .addTransition(MEDIUM_GEAR, Decelerate.class, LOW_GEAR, decelerateAction())
                .addTransition(LOW_GEAR, Decelerate.class, STOPPED, decelerateAction())
                .addTransition(STOPPED, Decelerate.class, REVERSE, decelerateAction());
    }

    private void addEdgeCaseTransitions(
            CarStateMachine sm) {

        sm.addTransition(REVERSE, Decelerate.class, REVERSE, cantDecelerateMore())
                .addTransition(HIGH_GEAR, Accelerate.class, HIGH_GEAR, cantAccelerateMore());
    }
}

```

</details>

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

> [!Note]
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
