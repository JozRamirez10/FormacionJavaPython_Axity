package com.axity.renta_vehiculos.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.axity.renta_vehiculos.entities.Vehicle;
import com.axity.renta_vehiculos.enums.ConditionStatus;
import com.axity.renta_vehiculos.enums.VehicleStatus;

public interface VehicleRepository extends JpaRepository<Vehicle, Long> {
    boolean existsByPlateNumberIgnoreCase(String plateNumber);
    List<Vehicle> findAllByOrderByIdDesc();
    List<Vehicle> findByStatusAndConditionStatusNotOrderByIdDesc(VehicleStatus status, ConditionStatus conditionStatus);
    long countByStatus(VehicleStatus status);
}