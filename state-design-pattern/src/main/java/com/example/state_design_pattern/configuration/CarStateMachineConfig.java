package com.example.state_design_pattern.configuration;

import static com.example.state_design_pattern.domain.car.CarStateType.HIGH_GEAR;
import static com.example.state_design_pattern.domain.car.CarStateType.LOW_GEAR;
import static com.example.state_design_pattern.domain.car.CarStateType.MEDIUM_GEAR;
import static com.example.state_design_pattern.domain.car.CarStateType.REVERSE;
import static com.example.state_design_pattern.domain.car.CarStateType.STOPPED;

import java.util.function.BiConsumer;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.example.state_design_pattern.domain.car.Car;
import com.example.state_design_pattern.domain.car.CarStateMachine;
import com.example.state_design_pattern.domain.car.events.Accelerate;
import com.example.state_design_pattern.domain.car.events.Decelerate;

import lombok.extern.slf4j.Slf4j;

@Configuration
@Slf4j
public class CarStateMachineConfig {

    @Bean
    CarStateMachine carStateMachine() {
        CarStateMachine sm = new CarStateMachine();

        addAccelerateTransitions(sm);
        addDecelerateTransitions(sm);
        addEdgeCaseTransitions(sm);

        return sm;
    }

    /** Action for accelerating a car */
    @Bean
    BiConsumer<Car, Accelerate> accelerateAction() {
        return (car, event) -> {
            log.info("Car " + car.getId() + " accelerating on street: " + event.street());
        };
    }

    /** Action for decelerating a car */
    @Bean
    BiConsumer<Car, Decelerate> decelerateAction() {
        return (car, event) -> {
            if (event.streetMaxSpeed() < 0)
                log.info("Negative speed ?");
            else
                log.info("Car " + car.getId() + " decelerating to max speed: "
                        + event.streetMaxSpeed());
        };
    }

    /** Action for when a car can't accelerate more */
    private BiConsumer<Car, Accelerate> cantAccelerateMore() {
        return (car, event) -> {
            log.info("Car " + car.getId() + " can't accelerate more, already in high gear");
        };
    }

    /** Action for when a car can't decelerate more */
    private BiConsumer<Car, Decelerate> cantDecelerateMore() {
        return (car, event) -> {
            log.info("Car " + car.getId() + " can't decelerate more, already in reverse");
        };
    }

    private void addAccelerateTransitions(
            CarStateMachine sm) {

        sm.addTransition(REVERSE, Accelerate.class, STOPPED, accelerateAction())
                .addTransition(STOPPED, Accelerate.class, LOW_GEAR,
                        accelerateAction())
                .addTransition(LOW_GEAR, Accelerate.class, MEDIUM_GEAR,
                        accelerateAction())
                .addTransition(MEDIUM_GEAR, Accelerate.class, HIGH_GEAR,
                        accelerateAction());
    }

    private void addDecelerateTransitions(
            CarStateMachine sm) {

        sm.addTransition(HIGH_GEAR, Decelerate.class, MEDIUM_GEAR, decelerateAction())
                .addTransition(MEDIUM_GEAR, Decelerate.class, LOW_GEAR, decelerateAction())
                .addTransition(LOW_GEAR, Decelerate.class, STOPPED, decelerateAction())
                .addTransition(STOPPED, Decelerate.class, REVERSE, decelerateAction());
    }

    private void addEdgeCaseTransitions(
            CarStateMachine sm) {

        sm.addTransition(REVERSE, Decelerate.class, REVERSE, cantDecelerateMore())
                .addTransition(HIGH_GEAR, Accelerate.class, HIGH_GEAR, cantAccelerateMore());
    }
}
