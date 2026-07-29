## Table of Contents

- [Table of Contents](#table-of-contents)
- [Project Overview](#project-overview)
  - [Car Entity](#car-entity)
  - [Car State Enum and Interface](#car-state-enum-and-interface)
- [State Modeling](#state-modeling)
  - [State Beans and Service Lookup](#state-beans-and-service-lookup)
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

Instead of using large `if/else` or `switch` blocks, transitions are delegated to **state classes** managed by the Spring container.

### Car Entity

The `Car` entity stores:

- `id`
- `color`
- `brand`
- `model`
- `currentStateType` (enum)

When a car is created, it starts in `STOPPED`.

### Car State Enum and Interface

The `CarStateType` enum defines the possible states, which is used for persisting the current state in the database:

```java
public enum CarStateType {
    REVERSE,STOPPED,LOW_GEAR,MEDIUM_GEAR,HIGH_GEAR;
}
```

However, the actual behavior is implemented in the `CarState` interface and its concrete implementations:

```java
public interface CarState {
    /** guard for checking if the car is in the correct state */
    default void guardCurrentState(Car car) {
        if (car.getCurrentStateType() != getStateName()) {
            throw new IllegalStateException("Invalid state transition from "
                    + car.getCurrentStateType() + " to " + getStateName());
        }
    }

    void accelerate(Car car);

    void decelerate(Car car);

    CarStateType getStateName(); // Corresponding enum value for this state
}
```

> [!NOTE]
> The **accelerate** and **decelerate** behaviors are delegated to a state bean, executed on the service layer. Which you can see that bellow.

## State Modeling

### State Beans and Service Lookup

Each transmission state is implemented as a Spring bean:

- `Reverse`
- `Stopped`
- `LowGear`
- `MediumGear`
- `HighGear`

`CarStateConfig` exposes these beans and assembles a `Map<CarStateType, CarState>`:

```java
@Configuration
public class CarStateConfig {
    @Bean
    Map<CarStateType, CarState> carStateMap(Set<CarState> carStates) {
        return carStates.stream()
                .collect(Collectors.toMap(CarState::getStateName, Function.identity()));
    }

    @Bean
    Reverse reverseState() { return new Reverse(); }

    @Bean
    Stopped stoppedState() { return new Stopped(); }
    // ... continues
}
```

`CarService` uses that map to find the correct state implementation for the car's current enum value, then calls `accelerate(...)` or `decelerate(...)` on that bean:

```java
@Service
@RequiredArgsConstructor
public class CarService {
    private final CarRepository repository;
    private final Map<CarStateType, CarState> map;

    /** retrieve the corresponding state bean */
    private CarState getCarStateOrThrow(CarStateType stateType) {
        var carState = map.get(stateType);
        if (carState == null) {
            throw new RuntimeException("Car state not found for type: " + stateType);
        }
        return carState;
    }

    public Car accelerateCar(Long id) {
        var car = findCarByIdOrThrow(id);
        getCarStateOrThrow(car.getCurrentStateType()).accelerate(car);
        return repository.save(car);
    }

    public Car decelerateCar(Long id) {
        var car = findCarByIdOrThrow(id);
        getCarStateOrThrow(car.getCurrentStateType()).decelerate(car);
        return repository.save(car);
    }

    /** other methods */
}
```

### Implemented Transitions

Linear transition order:

`REVERSE <-> STOPPED <-> LOW_GEAR <-> MEDIUM_GEAR <-> HIGH_GEAR`

Transition rules in this implementation:

- `REVERSE`: can only accelerate to `STOPPED`; decelerate does nothing.
- `STOPPED`: accelerate to `LOW_GEAR`, decelerate to `REVERSE`.
- `LOW_GEAR`: accelerate to `MEDIUM_GEAR`, decelerate to `STOPPED`.
- `MEDIUM_GEAR`: accelerate to `HIGH_GEAR`, decelerate to `LOW_GEAR`.
- `HIGH_GEAR`: decelerate to `MEDIUM_GEAR`; accelerate does nothing.

## API Endpoints

Base URL (with context path): `http://localhost:8080/api`

| Method | Endpoint                 | Description                          |
|--------|--------------------------|--------------------------------------|
| GET    | `/car`                   | List all cars                        |
| POST   | `/car`                   | Create a new car (starts in STOPPED) |
| POST   | `/car/{id}/accelerate`   | Move one state forward               |
| POST   | `/car/{id}/decelerate`   | Move one state backward              |

H2 Console:

- `http://localhost:8080/api/h2-console`

Swagger UI:

- `http://localhost:8080/api/swagger-ui.html`

## Project Structure

Workspace root:

```text
.
├── img/
│   ├── state-desing-pattern.svg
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
│   │   │   ├── config/CarStateConfig.java
│   │   │   ├── controller/CarController.java
│   │   │   ├── domain/car/
│   │   │   │   ├── Car.java
│   │   │   │   └── states/
│   │   │   │       ├── CarState.java
│   │   │   │       ├── CarStateType.java
│   │   │   │       ├── Reverse.java
│   │   │   │       ├── Stopped.java
│   │   │   │       ├── LowGear.java
│   │   │   │       ├── MediumGear.java
│   │   │   │       └── HighGear.java
│   │   │   ├── dto/
│   │   │   ├── repository/
│   │   │   └── service/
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
