package com.example.state_design_pattern.service;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.example.state_design_pattern.domain.car.Car;
import com.example.state_design_pattern.domain.car.states.CarState;
import com.example.state_design_pattern.domain.car.states.CarStateType;
import com.example.state_design_pattern.repository.CarRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CarService {
    private final CarRepository repository;
    private final Map<CarStateType, CarState> map;

    private Car findCarByIdOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Car not found with id: " + id));
    }

    private CarState getCarStateOrThrow(CarStateType stateType) {
        var carState = map.get(stateType);
        if (carState == null) {
            throw new RuntimeException("Car state not found for type: " + stateType);
        }
        return carState;
    }

    public List<Car> listCars() { return repository.findAll(); }

    public Car saveCar(Car car) { return repository.save(car); }

    public Car accelerateCar(Long id) {
        var car = findCarByIdOrThrow(id);
        getCarStateOrThrow(car.getCurrentStateType()).accelerate(car);
        return repository.save(car);
    }

    public Car decelerateCar(Long id) {
        var car = findCarByIdOrThrow(id);
        getCarStateOrThrow(car.getCurrentStateType()).decelerate(car);
        return repository.save(car);
    }

}
