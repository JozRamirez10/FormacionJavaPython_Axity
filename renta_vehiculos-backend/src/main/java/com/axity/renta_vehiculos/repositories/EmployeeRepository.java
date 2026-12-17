package com.axity.renta_vehiculos.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.axity.renta_vehiculos.entities.Employee;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    Optional<Employee> findByEmployeeNumber(String employeeNumber);
}