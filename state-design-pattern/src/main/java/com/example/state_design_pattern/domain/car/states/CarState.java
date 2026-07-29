package com.example.state_design_pattern.domain.car.states;

import com.example.state_design_pattern.domain.car.Car;

public interface CarState {
    default void guardCurrentState(Car car) {
        if (car.getCurrentStateType() != getStateName()) {
            throw new IllegalStateException("Invalid state transition from "
                    + car.getCurrentStateType() + " to " + getStateName());
        }
    }

    void accelerate(Car car);

    void decelerate(Car car);

    CarStateType getStateName();
}
