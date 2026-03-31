## Table of Contents

- [Table of Contents](#table-of-contents)
- [Project Overview](#project-overview)
  - [Uml Diagram](#uml-diagram)
  - [Car Entity](#car-entity)
- [State Modeling](#state-modeling)
  - [CarStateType as Enum + Factory](#carstatetype-as-enum--factory)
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

Instead of using large `if/else` or `switch` blocks, transitions are delegated to state classes.

### Uml Diagram

![State Design Pattern UML](img/state-design-pattern.svg)

### Car Entity

The `Car` entity stores:

- `id`
- `color`
- `brand`
- `model`
- `currentStateType`

When a car is created, it starts in `STOPPED`.

`accelerate()` and `decelerate()` call the current state's behavior:

- `currentStateType.getStateInstance().accelerate(this)`
- `currentStateType.getStateInstance().decelerate(this)`

## State Modeling

### CarStateType as Enum + Factory

`CarStateType` is intentionally used for two roles:

1. **Persisted identity**
   - The current state is stored directly in the database as an enum value.

2. **Behavior factory**
   - Each enum constant returns its runtime `CarState` implementation via `getStateInstance()`.

This keeps persistence simple and behavior polymorphic, and since the `CarState` implementations are stateless and simple, keeping `enum-as-factory` is pure and simple.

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
