package com.example.state_design_pattern.config;

import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.example.state_design_pattern.domain.car.states.CarState;
import com.example.state_design_pattern.domain.car.states.CarStateType;
import com.example.state_design_pattern.domain.car.states.HighGear;
import com.example.state_design_pattern.domain.car.states.LowGear;
import com.example.state_design_pattern.domain.car.states.MediumGear;
import com.example.state_design_pattern.domain.car.states.Reverse;
import com.example.state_design_pattern.domain.car.states.Stopped;

@Configuration
public class CarStateConfig {

    @Bean
    Map<CarStateType, CarState> carStateMap(Set<CarState> carStates) {
        return carStates.stream()
                .collect(Collectors.toMap(CarState::getStateName, Function.identity()));
    }

    @Bean
    Reverse reverseState() { return new Reverse(); }

    @Bean
    Stopped stoppedState() { return new Stopped(); }

    @Bean
    LowGear lowGearState() { return new LowGear(); }

    @Bean
    MediumGear mediumGearState() { return new MediumGear(); }

    @Bean
    HighGear highGearState() { return new HighGear(); }
}
