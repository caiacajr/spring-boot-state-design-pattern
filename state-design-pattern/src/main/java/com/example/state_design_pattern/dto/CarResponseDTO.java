package com.example.state_design_pattern.dto;

import com.example.state_design_pattern.domain.car.Car;
import com.example.state_design_pattern.domain.car.states.CarStateType;

public record CarResponseDTO(
        Long id,
        String color,
        String brand,
        String model,
        CarStateType currentStateType) {

    public Car toCar() { return new Car(id, color, brand, model, currentStateType); }

}
