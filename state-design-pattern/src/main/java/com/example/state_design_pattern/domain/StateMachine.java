package com.example.state_design_pattern.domain;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

import com.example.state_design_pattern.exception.InvalidTransition;

/**
 * A generic state machine implementation that allows for defining states,
 * events, and transitions.
 * 
 * @param <S> The type of the state, which must be an enum.
 * @param <E> The type of the event, which must be an enum.
 * @param <C> The type of the context, can be any object.
 */
public class StateMachine<S extends Enum<S>, E extends Enum<E>, C> {

    public record TransitionKey<S, E>(S state, E event) {}

    public record TransitionValue<S, C>(S state, Consumer<C> action) {}

    private final Map<TransitionKey<S, E>, TransitionValue<S, C>> transitions = new HashMap<>();

    /**
     * Adds a transition to the state machine.
     * 
     * @param state     The state to come from.
     * @param event     The event that triggers the transition.
     * @param nextState The state to transition to.
     * @param action    The action to execute when the transition is triggered.
     */
    public StateMachine<S, E, C> addTransition(S state, E event, S nextState, Consumer<C> action) {
        transitions.put(new TransitionKey<>(state, event),
                new TransitionValue<>(nextState, action));
        return this;
    }

    /**
     * Retrieves the transition value for a given state and event.
     * 
     * @param state The state to come from.
     * @param event The event that triggers the transition.
     * @return The transition value.
     * @throws InvalidTransition if no transition is found for the given state and
     *                           event.
     */
    public TransitionValue<S, C> getTransition(S state, E event) {
        var transition = transitions.get(new TransitionKey<>(state, event));
        if (transition == null) {
            throw new InvalidTransition(
                    "No transition found for state: " + state + " and event: " + event);
        }
        return transition;
    }

    /**
     * Handles the transition for a given state and event. Executes the action
     * associated with the transition and returns the next state.
     * 
     * @param state   The state to come from.
     * @param event   The event that triggers the transition.
     * @param context The context to pass to the action.
     * @return The next state.
     */
    public S handle(S state, E event, C context) {
        var transition = getTransition(state, event);
        transition.action().accept(context);
        return transition.state();
    }
}
