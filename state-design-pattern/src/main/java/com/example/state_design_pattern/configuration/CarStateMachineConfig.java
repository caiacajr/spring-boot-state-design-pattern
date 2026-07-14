package com.example.state_design_pattern.configuration;

import static com.example.state_design_pattern.domain.car.CarEventType.ACCELERATE;
import static com.example.state_design_pattern.domain.car.CarEventType.DECELERATE;
import static com.example.state_design_pattern.domain.car.CarStateType.HIGH_GEAR;
import static com.example.state_design_pattern.domain.car.CarStateType.LOW_GEAR;
import static com.example.state_design_pattern.domain.car.CarStateType.MEDIUM_GEAR;
import static com.example.state_design_pattern.domain.car.CarStateType.REVERSE;
import static com.example.state_design_pattern.domain.car.CarStateType.STOPPED;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.example.state_design_pattern.domain.StateMachine;
import com.example.state_design_pattern.domain.car.Car;
import com.example.state_design_pattern.domain.car.CarEventType;
import com.example.state_design_pattern.domain.car.CarStateType;

import lombok.extern.slf4j.Slf4j;

@Configuration
@Slf4j
public class CarStateMachineConfig {

    @Bean
    public StateMachine<CarStateType, CarEventType, Car> carStateMachine() {
        StateMachine<CarStateType, CarEventType, Car> sm = new StateMachine<>();

        sm = addAccelerateTransitions(sm);
        sm = addDecelerateTransitions(sm);
        sm = addEdgeCaseTransitions(sm);

        return sm;
    }

    private StateMachine<CarStateType, CarEventType, Car> addAccelerateTransitions(
            StateMachine<CarStateType, CarEventType, Car> sm) {

        return sm.addTransition(REVERSE, ACCELERATE, STOPPED, (car) -> {
            log.info("Accelerating from reverse to stopped");
        }).addTransition(STOPPED, ACCELERATE, LOW_GEAR, (car) -> {
            log.info("Accelerating from stopped to low gear");
        }).addTransition(LOW_GEAR, ACCELERATE, MEDIUM_GEAR, (car) -> {
            log.info("Accelerating from low gear to medium gear");
        }).addTransition(MEDIUM_GEAR, ACCELERATE, HIGH_GEAR, (car) -> {
            log.info("Accelerating from medium gear to high gear");
        });
    }

    private StateMachine<CarStateType, CarEventType, Car> addDecelerateTransitions(
            StateMachine<CarStateType, CarEventType, Car> sm) {

        return sm.addTransition(HIGH_GEAR, DECELERATE, MEDIUM_GEAR, (car) -> {
            log.info("Decelerating from high gear to medium gear");
        }).addTransition(MEDIUM_GEAR, DECELERATE, LOW_GEAR, (car) -> {
            log.info("Decelerating from medium gear to low gear");
        }).addTransition(LOW_GEAR, DECELERATE, STOPPED, (car) -> {
            log.info("Decelerating from low gear to stopped");
        }).addTransition(STOPPED, DECELERATE, REVERSE, (car) -> {
            log.info("Decelerating from stopped to reverse");
        });
    }

    private StateMachine<CarStateType, CarEventType, Car> addEdgeCaseTransitions(
            StateMachine<CarStateType, CarEventType, Car> sm) {

        return sm.addTransition(REVERSE, DECELERATE, REVERSE, (car) -> {
            log.info("Can't decelerate beyond reverse, staying in reverse");
        }).addTransition(HIGH_GEAR, ACCELERATE, HIGH_GEAR, (car) -> {
            log.info("Can't accelerate beyond high gear, staying in high gear");
        });
    }
}
