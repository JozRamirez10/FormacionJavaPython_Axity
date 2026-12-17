package com.axity.renta_vehiculos.controllers;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.axity.renta_vehiculos.dtos.requests.CreateRentalRequest;
import com.axity.renta_vehiculos.dtos.requests.ReturnRentalRequest;
import com.axity.renta_vehiculos.dtos.responses.RentalResponse;
import com.axity.renta_vehiculos.enums.ConditionStatus;
import com.axity.renta_vehiculos.enums.RentalStatus;
import com.axity.renta_vehiculos.exceptions.BusinessException;
import com.axity.renta_vehiculos.exceptions.GlobalExceptionHandler;
import com.axity.renta_vehiculos.exceptions.ResourceNotFoundException;
import com.axity.renta_vehiculos.services.RentalService;

@ExtendWith(MockitoExtension.class)
class RentalControllerTest {

    private MockMvc mockMvc;

    @Mock
    private RentalService rentalService;

    @InjectMocks
    private RentalController rentalController;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(rentalController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void create_debeRetornar201ConRentaActiva() throws Exception {
        RentalResponse response = new RentalResponse(
                10L, 1L, "Alejandro Torres", 2L, "ABC-101", "Nissan March (2023)",
                1L, "Carlos Mendoza", LocalDate.of(2026, 12, 17), LocalDate.of(2026, 12, 20),
                null, new BigDecimal("550.00"), new BigDecimal("1650.00"),
                ConditionStatus.OPTIMAL, null, RentalStatus.ACTIVE
        );

        when(rentalService.createRental(any(CreateRentalRequest.class), eq("EMP-001")))
                .thenReturn(response);

        mockMvc.perform(post("/api/rentals")
                        .principal(new UsernamePasswordAuthenticationToken("EMP-001", null))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "clientId": 1,
                                  "vehicleId": 2,
                                  "startDate": "2026-12-17",
                                  "endDate": "2026-12-20"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andExpect(jsonPath("$.totalAmount").value(1650.00));
    }

    @Test
    void create_cuandoVehiculoNoEstaDisponibleDebeRetornar400() throws Exception {
        when(rentalService.createRental(any(CreateRentalRequest.class), eq("EMP-001")))
                .thenThrow(new BusinessException("El vehículo no está disponible para renta en este momento"));

        mockMvc.perform(post("/api/rentals")
                        .principal(new UsernamePasswordAuthenticationToken("EMP-001", null))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "clientId": 1,
                                  "vehicleId": 2,
                                  "startDate": "2026-12-17",
                                  "endDate": "2026-12-20"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("El vehículo no está disponible para renta en este momento"));
    }

    @Test
    void registerReturn_debeRetornar200ConRentaCompletada() throws Exception {
        RentalResponse response = new RentalResponse(
                10L, 1L, "Alejandro Torres", 2L, "ABC-101", "Nissan March (2023)",
                1L, "Carlos Mendoza", LocalDate.of(2026, 12, 17), LocalDate.of(2026, 12, 20),
                LocalDate.of(2026, 12, 20), new BigDecimal("550.00"), new BigDecimal("1650.00"),
                ConditionStatus.OPTIMAL, ConditionStatus.OPTIMAL, RentalStatus.COMPLETED
        );

        when(rentalService.registerReturn(eq(10L), any(ReturnRentalRequest.class)))
                .thenReturn(response);

        mockMvc.perform(patch("/api/rentals/10/return")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "returnDate": "2026-12-20",
                                  "returnCondition": "OPTIMAL"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"))
                .andExpect(jsonPath("$.returnCondition").value("OPTIMAL"));
    }

    @Test
    void registerReturn_cuandoNoExisteRentaDebeRetornar404() throws Exception {
        when(rentalService.registerReturn(eq(99L), any(ReturnRentalRequest.class)))
                .thenThrow(new ResourceNotFoundException("Renta no encontrada con id: 99"));

        mockMvc.perform(patch("/api/rentals/99/return")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "returnDate": "2026-12-20",
                                  "returnCondition": "OPTIMAL"
                                }
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }
}