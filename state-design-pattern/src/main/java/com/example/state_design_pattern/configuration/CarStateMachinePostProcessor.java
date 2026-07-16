package com.example.state_design_pattern.configuration;

import java.lang.reflect.Field;

import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.stereotype.Component;

import com.example.state_design_pattern.domain.car.CarStateMachine;

import lombok.extern.slf4j.Slf4j;

/**
 * A BeanPostProcessor that processes the {@link CarStateMachine} bean after its
 * initialization. It scans the fields of the {@link CarStateMachine} for the
 * {@link CarStateMachine.Transition @CarStateMachine.Transition} annotation and
 * registers the transitions in the state machine.
 */
@Slf4j
@Component
public class CarStateMachinePostProcessor implements BeanPostProcessor {

    @Override
    public Object postProcessAfterInitialization(Object bean, String beanName)
            throws BeansException {

        if (bean instanceof CarStateMachine carSM) {
            Field[] fields = carSM.getClass().getDeclaredFields();

            for (var field : fields) {
                if (!field.isAnnotationPresent(CarStateMachine.Transition.class)) {
                    continue;
                }
                CarStateMachine.Transition[] transitions = field
                        .getAnnotationsByType(CarStateMachine.Transition.class);

                for (var transition : transitions) {
                    log.info(
                            "Registering transition: from {} on {} to {} with action {}",
                            transition.from(),
                            transition.on(),
                            transition.to(),
                            field.getName());
                    try {
                        field.setAccessible(true);

                        if (field.get(bean) instanceof CarStateMachine.Action action) {
                            carSM.addTransition(
                                    transition.from(),
                                    transition.on(),
                                    transition.to(),
                                    action);
                        } else {
                            throw new IllegalArgumentException(
                                    "Field %s is not of type Action".formatted(field.getName()));
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                        throw new RuntimeException(
                                "Error registering transition: " + e.getMessage(), e);
                    }
                }
            }
        }

        return bean;
    }
}
