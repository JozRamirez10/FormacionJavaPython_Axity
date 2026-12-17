package com.axity.renta_vehiculos.controllers;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.axity.renta_vehiculos.dtos.responses.ActiveRentalsReportResponse;
import com.axity.renta_vehiculos.dtos.responses.RentalsReportResponse;
import com.axity.renta_vehiculos.dtos.responses.VehicleAvailabilityReportResponse;
import com.axity.renta_vehiculos.services.ReportService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    @GetMapping("/rentals")
    public ResponseEntity<RentalsReportResponse> getRentalsReport(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
    ) {
        return ResponseEntity.ok(reportService.getRentalsReport(from, to));
    }

    @GetMapping("/active-rentals")
    public ResponseEntity<ActiveRentalsReportResponse> getActiveRentalsReport() {
        return ResponseEntity.ok(reportService.getActiveRentalsReport());
    }

    @GetMapping("/vehicle-availability")
    public ResponseEntity<VehicleAvailabilityReportResponse> getVehicleAvailabilityReport() {
        return ResponseEntity.ok(reportService.getVehicleAvailabilityReport());
    }
}