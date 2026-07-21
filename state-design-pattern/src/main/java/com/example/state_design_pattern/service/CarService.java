package com.example.state_design_pattern.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.state_design_pattern.domain.car.Car;
import com.example.state_design_pattern.domain.car.CarStateMachine;
import com.example.state_design_pattern.domain.car.events.Accelerate;
import com.example.state_design_pattern.domain.car.events.Decelerate;
import com.example.state_design_pattern.repository.CarRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CarService {
    private final CarRepository repository;
    private final CarStateMachine sm;

    private Car findCarByIdOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Car not found with id: " + id));
    }

    public List<Car> listCars() { return repository.findAll(); }

    public Car saveCar(Car car) { return repository.save(car); }

    public Car accelerateCar(Long id, String street) {
        var car = findCarByIdOrThrow(id);
        car.accelerate(sm, new Accelerate(street));
        return repository.save(car);
    }

    public Car decelerateCar(Long id, Integer streetMaxSpeed) {
        var car = findCarByIdOrThrow(id);
        car.decelerate(sm, new Decelerate(streetMaxSpeed));
        return repository.save(car);
    }

}
