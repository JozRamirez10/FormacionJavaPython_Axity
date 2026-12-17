package com.axity.renta_vehiculos.services;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.axity.renta_vehiculos.dtos.requests.VehicleRequest;
import com.axity.renta_vehiculos.dtos.responses.VehicleResponse;
import com.axity.renta_vehiculos.entities.Vehicle;
import com.axity.renta_vehiculos.entities.VehicleCategory;
import com.axity.renta_vehiculos.enums.ConditionStatus;
import com.axity.renta_vehiculos.enums.VehicleStatus;
import com.axity.renta_vehiculos.exceptions.BusinessException;
import com.axity.renta_vehiculos.exceptions.ResourceNotFoundException;
import com.axity.renta_vehiculos.repositories.RentalRepository;
import com.axity.renta_vehiculos.repositories.VehicleCategoryRepository;
import com.axity.renta_vehiculos.repositories.VehicleRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class VehicleService {

    private final VehicleRepository vehicleRepository;
    private final VehicleCategoryRepository categoryRepository;
    private final RentalRepository rentalRepository;

    @Transactional(readOnly = true)
    public List<VehicleResponse> findAll(Long categoryId, VehicleStatus status) {
        return vehicleRepository.findAllByOrderByIdDesc().stream()
                .filter(v -> categoryId == null || v.getCategory().getId().equals(categoryId))
                .filter(v -> status == null || v.getStatus() == status)
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<VehicleResponse> findAvailable(Long categoryId) {
        return vehicleRepository
                .findByStatusAndConditionStatusNotOrderByIdDesc(
                        VehicleStatus.AVAILABLE, ConditionStatus.MECHANICAL_FAILURE)
                .stream()
                .filter(v -> categoryId == null || v.getCategory().getId().equals(categoryId))
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public VehicleResponse findById(Long id) {
        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehículo no encontrado con id: " + id));
        return toResponse(vehicle);
    }

    @Transactional
    public VehicleResponse create(VehicleRequest request) {
        String plate = request.plateNumber().trim().toUpperCase();
        if (vehicleRepository.existsByPlateNumberIgnoreCase(plate)) {
            throw new BusinessException("Ya existe un vehículo con la placa: " + plate);
        }

        VehicleCategory category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Categoría no encontrada con id: " + request.categoryId()));

        ConditionStatus condition = request.conditionStatus() != null
                ? request.conditionStatus()
                : ConditionStatus.OPTIMAL;

        VehicleStatus status = resolveStatus(request.status(), condition, VehicleStatus.AVAILABLE);
        if (status == VehicleStatus.RENTED) {
            throw new BusinessException("Un vehículo nuevo no puede registrarse directamente como RENTED");
        }

        Vehicle vehicle = Vehicle.builder()
                .plateNumber(plate)
                .brand(request.brand().trim())
                .model(request.model().trim())
                .modelYear(request.modelYear())
                .features(request.features().trim())
                .category(category)
                .dailyRate(request.dailyRate())
                .status(status)
                .conditionStatus(condition)
                .build();

        return toResponse(vehicleRepository.save(vehicle));
    }

    @Transactional
    public VehicleResponse update(Long id, VehicleRequest request) {
        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehículo no encontrado con id: " + id));

        String plate = request.plateNumber().trim().toUpperCase();
        if (!vehicle.getPlateNumber().equalsIgnoreCase(plate)
                && vehicleRepository.existsByPlateNumberIgnoreCase(plate)) {
            throw new BusinessException("Ya existe otro vehículo con la placa: " + plate);
        }

        VehicleCategory category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Categoría no encontrada con id: " + request.categoryId()));

        ConditionStatus condition = request.conditionStatus() != null
                ? request.conditionStatus()
                : vehicle.getConditionStatus();

        VehicleStatus newStatus;
        if (vehicle.getStatus() == VehicleStatus.RENTED) {
            if (request.status() != null && request.status() != VehicleStatus.RENTED) {
                throw new BusinessException("No se puede cambiar el estado de un vehículo rentado; registre primero la devolución");
            }
            newStatus = VehicleStatus.RENTED;
        } else {
            if (request.status() == VehicleStatus.RENTED) {
                throw new BusinessException("El estado RENTED solo se asigna mediante una operación de renta");
            }
            newStatus = resolveStatus(request.status(), condition, vehicle.getStatus());
        }

        vehicle.setPlateNumber(plate);
        vehicle.setBrand(request.brand().trim());
        vehicle.setModel(request.model().trim());
        vehicle.setModelYear(request.modelYear());
        vehicle.setFeatures(request.features().trim());
        vehicle.setCategory(category);
        vehicle.setDailyRate(request.dailyRate());
        vehicle.setStatus(newStatus);
        vehicle.setConditionStatus(condition);

        return toResponse(vehicleRepository.save(vehicle));
    }

    @Transactional
    public void delete(Long id) {
        if (!vehicleRepository.existsById(id)) {
            throw new ResourceNotFoundException("Vehículo no encontrado con id: " + id);
        }
        if (rentalRepository.existsByVehicleId(id)) {
            throw new BusinessException("No se puede eliminar el vehículo porque tiene rentas registradas");
        }
        vehicleRepository.deleteById(id);
    }

    private VehicleStatus resolveStatus(VehicleStatus requestedStatus, ConditionStatus condition, VehicleStatus defaultStatus) {
        if (condition == ConditionStatus.MECHANICAL_FAILURE) {
            if (requestedStatus == VehicleStatus.AVAILABLE) {
                throw new BusinessException("Un vehículo con falla mecánica no puede estar disponible para rentar");
            }
            return VehicleStatus.UNAVAILABLE;
        }
        return requestedStatus != null ? requestedStatus : defaultStatus;
    }

    public VehicleResponse toResponse(Vehicle vehicle) {
        return new VehicleResponse(
                vehicle.getId(),
                vehicle.getPlateNumber(),
                vehicle.getBrand(),
                vehicle.getModel(),
                vehicle.getModelYear(),
                vehicle.getFeatures(),
                vehicle.getCategory().getId(),
                vehicle.getCategory().getName(),
                vehicle.getDailyRate(),
                vehicle.getStatus(),
                vehicle.getConditionStatus()
        );
    }
}