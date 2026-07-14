package com.example.state_design_pattern.exception;

public class InvalidTransition extends RuntimeException {
    public InvalidTransition(String message) { super(message); }
}
