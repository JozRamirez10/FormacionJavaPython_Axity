package com.axity.renta_vehiculos.services;

import java.math.BigDecimal;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.axity.renta_vehiculos.dtos.requests.CreateRentalRequest;
import com.axity.renta_vehiculos.dtos.requests.ReturnRentalRequest;
import com.axity.renta_vehiculos.dtos.responses.RentalResponse;
import com.axity.renta_vehiculos.entities.Client;
import com.axity.renta_vehiculos.entities.Employee;
import com.axity.renta_vehiculos.entities.Rental;
import com.axity.renta_vehiculos.entities.Vehicle;
import com.axity.renta_vehiculos.enums.ConditionStatus;
import com.axity.renta_vehiculos.enums.RentalStatus;
import com.axity.renta_vehiculos.enums.VehicleStatus;
import com.axity.renta_vehiculos.exceptions.BusinessException;
import com.axity.renta_vehiculos.exceptions.ResourceNotFoundException;
import com.axity.renta_vehiculos.repositories.ClientRepository;
import com.axity.renta_vehiculos.repositories.EmployeeRepository;
import com.axity.renta_vehiculos.repositories.RentalRepository;
import com.axity.renta_vehiculos.repositories.VehicleRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RentalService {

    private final RentalRepository rentalRepository;
    private final ClientRepository clientRepository;
    private final VehicleRepository vehicleRepository;
    private final EmployeeRepository employeeRepository;

    @Value("${app.business.max-rental-days:30}")
    private int maxRentalDays;

    @Transactional(readOnly = true)
    public List<RentalResponse> findAll(RentalStatus status) {
        List<Rental> rentals = (status != null)
                ? rentalRepository.findByStatusOrderByStartDateDescIdDesc(status)
                : rentalRepository.findAllByOrderByStartDateDescIdDesc();

        return rentals.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public RentalResponse findById(Long id) {
        Rental rental = rentalRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Renta no encontrada con id: " + id));
        return toResponse(rental);
    }

    @Transactional
    public RentalResponse createRental(CreateRentalRequest request, String employeeNumber) {
        if (request.endDate().isBefore(request.startDate())) {
            throw new BusinessException("La fecha de fin no puede ser anterior a la fecha de inicio");
        }

        long days = Math.max(1, ChronoUnit.DAYS.between(request.startDate(), request.endDate()));
        if (days > maxRentalDays) {
            throw new BusinessException("El periodo máximo permitido de renta es de " + maxRentalDays + " días");
        }

        Client client = clientRepository.findById(request.clientId())
                .orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado con id: " + request.clientId()));

        Vehicle vehicle = vehicleRepository.findById(request.vehicleId())
                .orElseThrow(() -> new ResourceNotFoundException("Vehículo no encontrado con id: " + request.vehicleId()));

        Employee employee = employeeRepository.findByEmployeeNumber(employeeNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Empleado no encontrado: " + employeeNumber));

        if (vehicle.getConditionStatus() == ConditionStatus.MECHANICAL_FAILURE) {
            throw new BusinessException("El vehículo presenta fallas mecánicas y no puede ser rentado");
        }
        if (vehicle.getStatus() != VehicleStatus.AVAILABLE
                || rentalRepository.existsByVehicleIdAndStatus(vehicle.getId(), RentalStatus.ACTIVE)) {
            throw new BusinessException("El vehículo no está disponible para renta en este momento");
        }

        BigDecimal totalAmount = vehicle.getDailyRate().multiply(BigDecimal.valueOf(days));

        Rental rental = Rental.builder()
                .client(client)
                .vehicle(vehicle)
                .employee(employee)
                .startDate(request.startDate())
                .endDate(request.endDate())
                .dailyRate(vehicle.getDailyRate())
                .totalAmount(totalAmount)
                .initialCondition(vehicle.getConditionStatus())
                .status(RentalStatus.ACTIVE)
                .build();

        vehicle.setStatus(VehicleStatus.RENTED);
        vehicleRepository.save(vehicle);

        return toResponse(rentalRepository.save(rental));
    }

    @Transactional
    public RentalResponse registerReturn(Long rentalId, ReturnRentalRequest request) {
        Rental rental = rentalRepository.findById(rentalId)
                .orElseThrow(() -> new ResourceNotFoundException("Renta no encontrada con id: " + rentalId));

        if (rental.getStatus() != RentalStatus.ACTIVE) {
            throw new BusinessException("Esta renta ya fue devuelta anteriormente");
        }
        if (request.returnDate().isBefore(rental.getStartDate())) {
            throw new BusinessException("La fecha de devolución no puede ser anterior a la fecha de inicio");
        }

        rental.setReturnDate(request.returnDate());
        rental.setReturnCondition(request.returnCondition());
        rental.setStatus(RentalStatus.COMPLETED);

        Vehicle vehicle = rental.getVehicle();
        vehicle.setConditionStatus(request.returnCondition());
        vehicle.setStatus(
                request.returnCondition() == ConditionStatus.MECHANICAL_FAILURE
                        ? VehicleStatus.UNAVAILABLE
                        : VehicleStatus.AVAILABLE
        );

        vehicleRepository.save(vehicle);
        return toResponse(rentalRepository.save(rental));
    }

    public RentalResponse toResponse(Rental rental) {
        Vehicle v = rental.getVehicle();
        String vehicleInfo = v.getBrand() + " " + v.getModel() + " (" + v.getModelYear() + ")";

        return new RentalResponse(
                rental.getId(),
                rental.getClient().getId(),
                rental.getClient().getFullName(),
                v.getId(),
                v.getPlateNumber(),
                vehicleInfo,
                rental.getEmployee().getId(),
                rental.getEmployee().getFullName(),
                rental.getStartDate(),
                rental.getEndDate(),
                rental.getReturnDate(),
                rental.getDailyRate(),
                rental.getTotalAmount(),
                rental.getInitialCondition(),
                rental.getReturnCondition(),
                rental.getStatus()
        );
    }
}