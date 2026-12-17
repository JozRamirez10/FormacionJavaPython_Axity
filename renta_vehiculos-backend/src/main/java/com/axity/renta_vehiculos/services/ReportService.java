package com.axity.renta_vehiculos.services;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.axity.renta_vehiculos.dtos.responses.ActiveRentalsReportResponse;
import com.axity.renta_vehiculos.dtos.responses.RentalResponse;
import com.axity.renta_vehiculos.dtos.responses.RentalsReportResponse;
import com.axity.renta_vehiculos.dtos.responses.VehicleAvailabilityReportResponse;
import com.axity.renta_vehiculos.dtos.responses.VehicleResponse;
import com.axity.renta_vehiculos.enums.RentalStatus;
import com.axity.renta_vehiculos.enums.VehicleStatus;
import com.axity.renta_vehiculos.repositories.RentalRepository;
import com.axity.renta_vehiculos.repositories.VehicleRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final RentalRepository rentalRepository;
    private final VehicleRepository vehicleRepository;
    private final RentalService rentalService;
    private final VehicleService vehicleService;

    @Value("${app.business.currency:MXN}")
    private String currency;

    @Transactional(readOnly = true)
    public RentalsReportResponse getRentalsReport(LocalDate from, LocalDate to) {
        List<RentalResponse> rentals = rentalRepository.findAllByOrderByStartDateDescIdDesc().stream()
                .filter(r -> from == null || !r.getStartDate().isBefore(from))
                .filter(r -> to == null || !r.getStartDate().isAfter(to))
                .map(rentalService::toResponse)
                .toList();

        BigDecimal totalRevenue = rentals.stream()
                .map(RentalResponse::totalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new RentalsReportResponse(rentals.size(), totalRevenue, currency, rentals);
    }

    @Transactional(readOnly = true)
    public ActiveRentalsReportResponse getActiveRentalsReport() {
        List<RentalResponse> activeRentals = rentalRepository
                .findByStatusOrderByStartDateDescIdDesc(RentalStatus.ACTIVE)
                .stream()
                .map(rentalService::toResponse)
                .toList();

        return new ActiveRentalsReportResponse(activeRentals.size(), activeRentals);
    }

    @Transactional(readOnly = true)
    public VehicleAvailabilityReportResponse getVehicleAvailabilityReport() {
        List<VehicleResponse> vehicles = vehicleRepository.findAllByOrderByIdDesc().stream()
                .map(vehicleService::toResponse)
                .toList();

        long available = vehicleRepository.countByStatus(VehicleStatus.AVAILABLE);
        long rented = vehicleRepository.countByStatus(VehicleStatus.RENTED);
        long unavailable = vehicleRepository.countByStatus(VehicleStatus.UNAVAILABLE);

        return new VehicleAvailabilityReportResponse(
                vehicles.size(),
                available,
                rented,
                unavailable,
                vehicles
        );
    }
}