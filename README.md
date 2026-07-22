## Project Overview

This project have the **objective** of demonstrating different approaches to implementing the **State Design Pattern** in a Spring Boot REST API.

Each approach is implemented in a different branch, listed here in order of implementation and complexity (complex events, actions, etc.). Each implementation has its own `README.md` describing the implementation details, how to run and etc.
- `OOP`: 
  - Object-Oriented Programming approach with a `Car` class and a `CarState` interface with concrete implementations for each state.
  - The **transitions are simple** and has no action associated with them, except transitioning to another state.
  - It uses a simple `Factory` for states logic, which is not the best approach but it's good enough to demonstrate the pattern.
- `SM`: 
  - Second implementation using a **Abstract State Machine**.
  - It steps up the complexity by introducing **actions** associated with transitions and a common **context**.
  - The `State` and `Event` are represented as enums.
  - The transitions are registered **manually** in a `@Configuration` class.
- `SM_automatic_transition_definition_with_bean_post_processor`:
  - The name is huge because that day I had no creativity, but the important part is that this implementation extends the `SM` implementation by:
    - Adding annotations-based approach to define transitions in the `CarStateMachine` class.
      - like `@Transition(from = REVERSE, on = ACCELERATE, to = STOPPED) private Action accelerateFromReverse = (car) -> { ... }`
    - Implementing a `BeanPostProcessor` to automatically register the transitions in the state machine, instead of doing it manually in a configuration class.
    - I confess that there is better ways to do this automation, but that was the first one that came to my mind and it works, so I left it like that.
- `SM_rich_events`:
    - That is the last implementation and my favorite one, because now it allows the **events to have associated parameters**.
    - For example, instead of having a `Car` instance with a `CarStateEnum` that calls the `StateMachine` using a `CarEventEnum`, now the event can be an object with specific parameters, like `public record Accelerate(String street) {}`, and an instance of that object is passed to the `StateMachine`, that automatically calls the **action** associated with the **current state** and **the event class type**.

## Future Improvements

- `Automatic transitions`: The current way of defining transitions using annotations is a very amateur implementation (see explanation [here](https://github.com/caiacajr/spring-boot-state-design-pattern/tree/SM_automatic_transition_definition_with_bean_post_processor#state-registration)).
  - Instead of using an annotation on top of `Consumer<C>` fields of a `StateMachine` concrete class, we could use it on top of bean methods, like: 
    ```java
    @Bean 
    @Transition(from = REVERSE, on = ACCELERATE, to = STOPPED) 
    @Transition(from = {STOPPED, IDLE}, on = ACCELERATE, to = MOVING)
    Consumer<Car> accelerateFromReverse(Car car) { ... }
    ```
  - An advantage of this approach is that we could use the same method for multiple transitions, and not multiple instances of the same method (thanks to the `@Bean` and `@Configuration` from Spring).
  - Another advantage is that the 
- `Guards`: The current implementation uses only a BiConsumer<C, E> as an **action**, but we could extend it to use another BiConsumer<C, E> as a **guard** (even though we could put the guard logic inside the action, but it's preferable to separate them).
- `Hierarchically nested states`: The current implementation does not support nested states, but allowing that would be a real step up.
  - As a reference for what I'm saying, see [wikipedia](https://en.wikipedia.org/wiki/UML_state_machine#Hierarchically_nested_states).