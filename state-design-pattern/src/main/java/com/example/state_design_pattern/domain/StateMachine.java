package com.example.state_design_pattern.domain;

import java.util.HashMap;
import java.util.Map;
import java.util.function.BiConsumer;

import com.example.state_design_pattern.exception.InvalidTransition;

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
}
