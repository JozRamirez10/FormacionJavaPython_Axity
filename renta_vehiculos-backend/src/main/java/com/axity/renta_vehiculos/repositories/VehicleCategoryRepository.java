package com.axity.renta_vehiculos.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.axity.renta_vehiculos.entities.VehicleCategory;

public interface VehicleCategoryRepository extends JpaRepository<VehicleCategory, Long> {
}