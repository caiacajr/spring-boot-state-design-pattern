package com.example.state_design_pattern.dto;

import com.example.state_design_pattern.domain.car.Car;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CarPostRequestDTO {

    @NotBlank(message = "Color is required")
    private String color;
    @NotBlank(message = "Brand is required")
    private String brand;
    @NotBlank(message = "Model is required")
    private String model;

    public Car toCar() { return new Car(null, color, brand, model); }

}
