package com.example.state_design_pattern.domain.car.states;

import com.example.state_design_pattern.domain.car.Car;

public class HighGear implements CarState {

    @Override
    public void accelerate(Car car) { return; }

    @Override
    public void decelerate(Car car) { car.setCurrentStateType(CarStateType.MEDIUM_GEAR); }

    @Override
    public CarStateType getStateName() { return CarStateType.HIGH_GEAR; }

}
