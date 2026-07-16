package com.example.state_design_pattern.domain.car;

import static com.example.state_design_pattern.domain.car.CarEventType.ACCELERATE;
import static com.example.state_design_pattern.domain.car.CarEventType.DECELERATE;
import static com.example.state_design_pattern.domain.car.CarStateType.HIGH_GEAR;
import static com.example.state_design_pattern.domain.car.CarStateType.LOW_GEAR;
import static com.example.state_design_pattern.domain.car.CarStateType.MEDIUM_GEAR;
import static com.example.state_design_pattern.domain.car.CarStateType.REVERSE;
import static com.example.state_design_pattern.domain.car.CarStateType.STOPPED;

import java.lang.annotation.ElementType;
import java.lang.annotation.Repeatable;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.function.Consumer;

import com.example.state_design_pattern.domain.StateMachine;

/**
 * A state machine implementation specifically for the Car domain, extending the
 * generic StateMachine class.
 */
public class CarStateMachine extends StateMachine<CarStateType, CarEventType, Car> {

    /** Concrete action interface */
    @FunctionalInterface
    public interface Action extends Consumer<Car> {}

    /**
     * An annotation for defining transitions in the car state machine. Must be used
     * on a Action field of this class.
     */
    @Target(ElementType.FIELD)
    @Retention(RetentionPolicy.RUNTIME)
    @Repeatable(Transitions.class)
    public @interface Transition {
        CarStateType from();

        CarEventType on();

        CarStateType to();
    }

    /** The container annotation for the repeatable {@link Transition} annotation */
    @Target(ElementType.FIELD)
    @Retention(RetentionPolicy.RUNTIME)
    public @interface Transitions { Transition[] value(); }

    @Transition(from = REVERSE, on = ACCELERATE, to = STOPPED)
    private Action accelerateFromReverse = (car) -> {
        System.out.println("Accelerating %d from reverse to stopped".formatted(car.getId()));
    };

    @Transition(from = STOPPED, on = ACCELERATE, to = LOW_GEAR)
    private Action accelerateFromStopped = (car) -> {
        System.out.println("Accelerating %d from stopped to low gear".formatted(car.getId()));
    };

    @Transition(from = LOW_GEAR, on = ACCELERATE, to = MEDIUM_GEAR)
    private Action accelerateFromLowGear = (car) -> {
        System.out.println("Accelerating %d from low gear to medium gear".formatted(car.getId()));
    };

    @Transition(from = MEDIUM_GEAR, on = ACCELERATE, to = HIGH_GEAR)
    private Action accelerateFromMediumGear = (car) -> {
        System.out.println("Accelerating %d from medium gear to high gear".formatted(car.getId()));
    };

    @Transition(from = HIGH_GEAR, on = ACCELERATE, to = HIGH_GEAR)
    private Action accelerateFromHighGear = (car) -> {
        System.out.println("Can't accelerate further the car %d".formatted(car.getId()));
    };

    @Transition(from = HIGH_GEAR, on = DECELERATE, to = MEDIUM_GEAR)
    private Action decelerateFromHighGear = (car) -> {
        System.out.println("Decelerating %d from high gear to medium gear".formatted(car.getId()));
    };

    @Transition(from = MEDIUM_GEAR, on = DECELERATE, to = LOW_GEAR)
    private Action decelerateFromMediumGear = (car) -> {
        System.out.println("Decelerating %d from medium gear to low gear".formatted(car.getId()));
    };

    @Transition(from = LOW_GEAR, on = DECELERATE, to = STOPPED)
    private Action decelerateFromLowGear = (car) -> {
        System.out.println("Decelerating %d from low gear to stopped".formatted(car.getId()));
    };

    @Transition(from = STOPPED, on = DECELERATE, to = REVERSE)
    private Action decelerateFromStopped = (car) -> {
        System.out.println("Decelerating %d from stopped to reverse".formatted(car.getId()));
    };

    @Transition(from = REVERSE, on = DECELERATE, to = REVERSE)
    private Action decelerateFromReverse = (car) -> {
        System.out.println("Can't decelerate further the car %d".formatted(car.getId()));
    };

}