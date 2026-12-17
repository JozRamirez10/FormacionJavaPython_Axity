package com.axity.renta_vehiculos.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.axity.renta_vehiculos.entities.Rental;
import com.axity.renta_vehiculos.enums.RentalStatus;

public interface RentalRepository extends JpaRepository<Rental, Long> {
    boolean existsByVehicleIdAndStatus(Long vehicleId, RentalStatus status);
    boolean existsByClientId(Long clientId);
    boolean existsByVehicleId(Long vehicleId);
    List<Rental> findAllByOrderByStartDateDescIdDesc();
    List<Rental> findByStatusOrderByStartDateDescIdDesc(RentalStatus status);
}