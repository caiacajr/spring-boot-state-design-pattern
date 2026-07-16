## Table of Contents

- [Table of Contents](#table-of-contents)
- [Project Overview](#project-overview)
  - [Car Entity](#car-entity)
- [State Modeling](#state-modeling)
  - [Generic State Machine](#generic-state-machine)
  - [State Registration](#state-registration)
    - [CarStateMachine.java](#carstatemachinejava)
    - [CarStateMachinePostProcessor.java](#carstatemachinepostprocessorjava)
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

Instead of using large `if/else` or `switch` blocks, transitions are delegated to a **state machine** configured in Spring with automatic transition registration.

> [!IMPORTANT]
> 
> this is actually the third implementation for this project, the first one can be seen in branch `OOP` and the second one in branch `SM` (state machine implementation with manual transition registration)

### Car Entity

The `Car` entity stores:

- `id`
- `color`
- `brand`
- `model`
- `currentStateType`

When a car is created, it starts in `STOPPED`.

`accelerate(stateMachine)` and `decelerate(stateMachine)` delegate to a abstract `StateMachine<CarStateType, CarEventType, Car>` class, following a strategy pattern. :

```java
public void accelerate(StateMachine<CarStateType, CarEventType, Car> sm) {
    var nextState = sm.handle(currentStateType, CarEventType.ACCELERATE, this);
    this.currentStateType = nextState;
}

public void decelerate(StateMachine<CarStateType, CarEventType, Car> sm) {
    var nextState = sm.handle(currentStateType, CarEventType.DECELERATE, this);
    this.currentStateType = nextState;
}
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

> [!Note]
>
> The `Consumer<C>` is a functional interface that accepts one argument and returns no result.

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

**First** we create a `CarStateMachine` class that extends the generic `StateMachine<CarStateType, CarEventType, Car>` and that also defines the transitions.

#### CarStateMachine.java

```java
package com.example.state_design_pattern.domain.car;

public class CarStateMachine extends StateMachine<CarStateType, CarEventType, Car> {

    /** Concrete action interface */
    @FunctionalInterface
    public interface Action extends Consumer<Car> {}

    /**
     * An annotation for defining transitions in the car state machine. Must be used
     * on a Action field of this class.
     */
    @Target(ElementType.FIELD)
    @Retention(RetentionPolicy.RUNTIME)
    @Repeatable(Transitions.class)
    public @interface Transition {
        CarStateType from();

        CarEventType on();

        CarStateType to();
    }

    /** The container annotation for the repeatable {@link Transition} annotation */
    @Target(ElementType.FIELD)
    @Retention(RetentionPolicy.RUNTIME)
    public @interface Transitions { Transition[] value(); }

    @Transition(from = REVERSE, on = ACCELERATE, to = STOPPED)
    private Action accelerateFromReverse = (car) -> {
        System.out.println("Accelerating %d from reverse to stopped".formatted(car.getId()));
    };

    @Transition(from = STOPPED, on = ACCELERATE, to = LOW_GEAR)
    private Action accelerateFromStopped = (car) -> {
        System.out.println("Accelerating %d from stopped to low gear".formatted(car.getId()));
    };

    // ... other transitions defined similarly
}
```

we also register it as a bean on the configuration class `CarStateMachineConfig`:

```java
@Configuration
public class CarStateMachineConfig {
    @Bean
    CarStateMachine carStateMachine() { return new CarStateMachine(); }
}
```

#### CarStateMachinePostProcessor.java

In order to register the transitions automatically using the `@Transition`, we will use a `BeanPostProcessor` to scan the `CarStateMachine` class for fields annotated with `@Transition` and register them in the state machine:

```java
@Slf4j
@Component
public class CarStateMachinePostProcessor implements BeanPostProcessor {

    @Override
    public Object postProcessAfterInitialization(Object bean, String beanName)
            throws BeansException {

        if (bean instanceof CarStateMachine carSM) {
            Field[] fields = carSM.getClass().getDeclaredFields();

            for (var field : fields) {
                if (!field.isAnnotationPresent(CarStateMachine.Transition.class)) {
                    continue;
                }
                CarStateMachine.Transition[] transitions = field
                        .getAnnotationsByType(CarStateMachine.Transition.class);

                for (var transition : transitions) {
                    log.info(
                            "Registering transition: from {} on {} to {} with action {}",
                            transition.from(),
                            transition.on(),
                            transition.to(),
                            field.getName());
                    try {
                        field.setAccessible(true);

                        if (field.get(bean) instanceof CarStateMachine.Action action) {
                            carSM.addTransition(
                                    transition.from(),
                                    transition.on(),
                                    transition.to(),
                                    action);
                        } else {
                            throw new IllegalArgumentException(
                                    "Field %s is not of type Action".formatted(field.getName()));
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                        throw new RuntimeException(
                                "Error registering transition: " + e.getMessage(), e);
                    }
                }
            }
        }

        return bean;
    }
}
```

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

| Method | Endpoint               | Description                          |
|--------|------------------------|--------------------------------------|
| GET    | `/car`                 | List all cars                        |
| POST   | `/car`                 | Create a new car (starts in STOPPED) |
| POST   | `/car/{id}/accelerate` | Move one state forward               |
| POST   | `/car/{id}/decelerate` | Move one state backward              |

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
│   │   │   │   ├── CarStateMachineConfig.java
│   │   │   │   └── CarStateMachinePostProcessor.java
│   │   │   ├── controller/CarController.java
│   │   │   ├── domain/
│   │   │   │   ├── StateMachine.java
│   │   │   │   └── car/
│   │   │   │       ├── Car.java
│   │   │   │       ├── CarStateMachine.java
│   │   │   │       ├── CarEventType.java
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
```

4. Decelerate car `1`

```http
POST http://localhost:8080/api/car/1/decelerate
```
