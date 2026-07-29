package com.example.state_design_pattern.domain.car.states;

import com.example.state_design_pattern.domain.car.Car;

public class Reverse implements CarState {

    @Override
    public void accelerate(Car car) {
        guardCurrentState(car);
        car.setCurrentStateType(CarStateType.STOPPED);
    }

    @Override
    public void decelerate(Car car) {
        guardCurrentState(car);
        /* do nothing */
    }

    @Override
    public CarStateType getStateName() { return CarStateType.REVERSE; }

}
