package com.example.state_design_pattern.domain.car.states;

import com.example.state_design_pattern.domain.car.Car;

public interface CarState {
    public abstract void accelerate(Car car);

    public abstract void decelerate(Car car);

    public abstract CarStateType getStateName();
}
