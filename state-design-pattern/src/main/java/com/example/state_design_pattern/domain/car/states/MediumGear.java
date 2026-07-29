package com.example.state_design_pattern.domain.car.states;

import com.example.state_design_pattern.domain.car.Car;

public class MediumGear implements CarState {

    @Override
    public void accelerate(Car car) {
        guardCurrentState(car);
        car.setCurrentStateType(CarStateType.HIGH_GEAR);
    }

    @Override
    public void decelerate(Car car) {
        guardCurrentState(car);
        car.setCurrentStateType(CarStateType.LOW_GEAR);
    }

    @Override
    public CarStateType getStateName() { return CarStateType.MEDIUM_GEAR; }

}
