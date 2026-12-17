package com.axity.renta_vehiculos.controllers;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.axity.renta_vehiculos.dtos.requests.CreateRentalRequest;
import com.axity.renta_vehiculos.dtos.requests.ReturnRentalRequest;
import com.axity.renta_vehiculos.dtos.responses.RentalResponse;
import com.axity.renta_vehiculos.enums.RentalStatus;
import com.axity.renta_vehiculos.services.RentalService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/rentals")
@RequiredArgsConstructor
public class RentalController {

    private final RentalService rentalService;

    @GetMapping
    public ResponseEntity<List<RentalResponse>> findAll(@RequestParam(required = false) RentalStatus status) {
        return ResponseEntity.ok(rentalService.findAll(status));
    }

    @GetMapping("/{id}")
    public ResponseEntity<RentalResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(rentalService.findById(id));
    }

    @PostMapping
    public ResponseEntity<RentalResponse> create(
            @Valid @RequestBody CreateRentalRequest request,
            Authentication authentication
    ) {
        String employeeNumber = authentication.getName();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(rentalService.createRental(request, employeeNumber));
    }

    @PatchMapping("/{id}/return")
    public ResponseEntity<RentalResponse> registerReturn(
            @PathVariable Long id,
            @Valid @RequestBody ReturnRentalRequest request
    ) {
        return ResponseEntity.ok(rentalService.registerReturn(id, request));
    }
}