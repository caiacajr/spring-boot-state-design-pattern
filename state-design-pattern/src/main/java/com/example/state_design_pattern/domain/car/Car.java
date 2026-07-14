package com.example.state_design_pattern.domain.car;

import com.example.state_design_pattern.domain.StateMachine;
import com.example.state_design_pattern.dto.CarResponseDTO;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Car {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String color;

    @Column(nullable = false)
    private String brand;

    @Column(nullable = false)
    private String model;

    @Column(nullable = false)
    private CarStateType currentStateType;

    public Car(Long id, String color, String brand, String model) {
        this.id = id;
        this.color = color;
        this.brand = brand;
        this.model = model;
        this.currentStateType = CarStateType.STOPPED;
    }

    public void accelerate(StateMachine<CarStateType, CarEventType, Car> sm) {
        var nextState = sm.handle(currentStateType, CarEventType.ACCELERATE, this);
        this.currentStateType = nextState;
    }

    public void decelerate(StateMachine<CarStateType, CarEventType, Car> sm) {
        var nextState = sm.handle(currentStateType, CarEventType.DECELERATE, this);
        this.currentStateType = nextState;
    }

    public CarResponseDTO toCarResponseDTO() {
        return new CarResponseDTO(id, color, brand, model, currentStateType);
    }
}