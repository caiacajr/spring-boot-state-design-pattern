package com.example.state_design_pattern.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.state_design_pattern.domain.StateMachine;
import com.example.state_design_pattern.domain.car.Car;
import com.example.state_design_pattern.domain.car.CarEventType;
import com.example.state_design_pattern.domain.car.CarStateType;
import com.example.state_design_pattern.repository.CarRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CarService {
    private final CarRepository repository;
    private final StateMachine<CarStateType, CarEventType, Car> sm;

    private Car findCarByIdOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Car not found with id: " + id));
    }

    public List<Car> listCars() { return repository.findAll(); }

    public Car saveCar(Car car) { return repository.save(car); }

    public Car accelerateCar(Long id) {
        var car = findCarByIdOrThrow(id);
        car.accelerate(sm);
        return repository.save(car);
    }

    public Car decelerateCar(Long id) {
        var car = findCarByIdOrThrow(id);
        car.decelerate(sm);
        return repository.save(car);
    }

}
