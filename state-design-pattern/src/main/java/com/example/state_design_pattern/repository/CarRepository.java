package com.example.state_design_pattern.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.state_design_pattern.domain.car.Car;

public interface CarRepository extends JpaRepository<Car, Long> {

}
