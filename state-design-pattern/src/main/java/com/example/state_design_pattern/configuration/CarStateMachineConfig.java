package com.example.state_design_pattern.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.example.state_design_pattern.domain.car.CarStateMachine;

@Configuration
public class CarStateMachineConfig {

    @Bean
    CarStateMachine carStateMachine() { return new CarStateMachine(); }
}
