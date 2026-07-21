package com.example.state_design_pattern.domain.car.events;

/**
 * Represents an event that triggers the car to decelerate.
 * 
 * @param streetMaxSpeed The maximum speed of the street on which the car is
 *                       decelerating.
 */
public record Decelerate(Integer streetMaxSpeed) {}
