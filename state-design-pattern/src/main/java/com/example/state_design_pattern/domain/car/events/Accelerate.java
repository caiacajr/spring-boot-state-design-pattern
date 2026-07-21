package com.example.state_design_pattern.domain.car.events;

/**
 * Represents an event that triggers the car to accelerate.
 * 
 * @param street The street on which the car is accelerating.
 */
public record Accelerate(String street) {}
