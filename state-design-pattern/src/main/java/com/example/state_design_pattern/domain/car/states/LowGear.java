package com.example.state_design_pattern.domain.car.states;

import com.example.state_design_pattern.domain.car.Car;

public class LowGear implements CarState {

    @Override
    public void accelerate(Car car) {
        guardCurrentState(car);
        car.setCurrentStateType(CarStateType.MEDIUM_GEAR);
    }

    @Override
    public void decelerate(Car car) {
        guardCurrentState(car);
        car.setCurrentStateType(CarStateType.STOPPED);
    }

    @Override
    public CarStateType getStateName() { return CarStateType.LOW_GEAR; }

}
