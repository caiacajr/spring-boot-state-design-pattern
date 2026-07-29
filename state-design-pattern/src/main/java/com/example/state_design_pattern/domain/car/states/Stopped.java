package com.example.state_design_pattern.domain.car.states;

import com.example.state_design_pattern.domain.car.Car;

public class Stopped implements CarState {

    @Override
    public void accelerate(Car car) {
        guardCurrentState(car);
        car.setCurrentStateType(CarStateType.LOW_GEAR);
    }

    @Override
    public void decelerate(Car car) {
        guardCurrentState(car);
        car.setCurrentStateType(CarStateType.REVERSE);
    }

    @Override
    public CarStateType getStateName() { return CarStateType.STOPPED; }

}
