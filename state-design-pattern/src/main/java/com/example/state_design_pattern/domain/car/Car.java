package com.example.state_design_pattern.domain.car;

import com.example.state_design_pattern.domain.car.events.Accelerate;
import com.example.state_design_pattern.domain.car.events.Decelerate;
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

    /**
     * Receives an car state machine and and accelerate event. Updates it's own
     * state
     * 
     * @param sm    CarStateMachine
     * @param event Accelerate event
     */
    public void accelerate(CarStateMachine sm, Accelerate event) {
        var nextState = sm.handle(currentStateType, event, this);
        this.currentStateType = nextState;
    }

    /**
     * Receives an car state machine and and decelerate event. Updates it's own
     * state
     * 
     * @param sm    CarStateMachine
     * @param event Decelerate event
     */
    public void decelerate(CarStateMachine sm, Decelerate event) {
        var nextState = sm.handle(currentStateType, event, this);
        this.currentStateType = nextState;
    }

    public CarResponseDTO toCarResponseDTO() {
        return new CarResponseDTO(id, color, brand, model, currentStateType);
    }
}