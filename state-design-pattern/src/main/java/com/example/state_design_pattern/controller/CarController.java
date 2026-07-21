package com.example.state_design_pattern.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.state_design_pattern.domain.car.Car;
import com.example.state_design_pattern.dto.CarPostRequestDTO;
import com.example.state_design_pattern.dto.CarResponseDTO;
import com.example.state_design_pattern.service.CarService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/car")
@RequiredArgsConstructor
@Slf4j
public class CarController {
    private final CarService service;

    @GetMapping
    public ResponseEntity<List<CarResponseDTO>> listCars() {
        log.info("request receive to list all cars");
        var cars = service.listCars();

        var response = cars.stream()
                .map(Car::toCarResponseDTO)
                .toList();

        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<CarResponseDTO> saveCar(@RequestBody CarPostRequestDTO carDTO) {
        log.info("request receive to save a new car: {}", carDTO);

        var car = carDTO.toCar();
        car = service.saveCar(car);
        var response = car.toCarResponseDTO();

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/{id}/accelerate")
    public ResponseEntity<CarResponseDTO> accelerateCar(
            @PathVariable Long id,
            @RequestBody String street) {
        log.info("request receive to accelerate car with id: {}", id);

        var car = service.accelerateCar(id, street);
        var response = car.toCarResponseDTO();

        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/decelerate")
    public ResponseEntity<CarResponseDTO> decelerateCar(
            @PathVariable Long id,
            @RequestBody Integer streetMaxSpeed) {
        log.info("request receive to decelerate car with id: {}", id);

        var car = service.decelerateCar(id, streetMaxSpeed);
        var response = car.toCarResponseDTO();

        return ResponseEntity.ok(response);
    }
}
