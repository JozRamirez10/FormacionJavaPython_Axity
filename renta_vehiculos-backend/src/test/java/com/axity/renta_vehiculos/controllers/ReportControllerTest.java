package com.axity.renta_vehiculos.controllers;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.axity.renta_vehiculos.dtos.responses.ActiveRentalsReportResponse;
import com.axity.renta_vehiculos.dtos.responses.RentalResponse;
import com.axity.renta_vehiculos.dtos.responses.RentalsReportResponse;
import com.axity.renta_vehiculos.dtos.responses.VehicleAvailabilityReportResponse;
import com.axity.renta_vehiculos.enums.ConditionStatus;
import com.axity.renta_vehiculos.enums.RentalStatus;
import com.axity.renta_vehiculos.exceptions.GlobalExceptionHandler;
import com.axity.renta_vehiculos.services.ReportService;

@ExtendWith(MockitoExtension.class)
class ReportControllerTest {

    private MockMvc mockMvc;

    @Mock
    private ReportService reportService;

    @InjectMocks
    private ReportController reportController;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(reportController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void getRentalsReport_conRangoDeFechasDebeRetornar200() throws Exception {
        LocalDate from = LocalDate.of(2026, 12, 1);
        LocalDate to = LocalDate.of(2026, 12, 31);

        RentalsReportResponse response = new RentalsReportResponse(
                1, new BigDecimal("1650.00"), "MXN", List.of()
        );
        when(reportService.getRentalsReport(from, to)).thenReturn(response);

        mockMvc.perform(get("/api/reports/rentals")
                        .param("from", "2026-12-01")
                        .param("to", "2026-12-31"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalRentals").value(1))
                .andExpect(jsonPath("$.totalRevenue").value(1650.00))
                .andExpect(jsonPath("$.currency").value("MXN"));
    }

    @Test
    void getActiveRentalsReport_debeRetornar200ConRentasActivas() throws Exception {
        RentalResponse rental = new RentalResponse(
                2L, 3L, "Roberto Díaz", 3L, "GHI-303", "Volkswagen Jetta (2024)",
                1L, "Carlos Mendoza", LocalDate.of(2026, 12, 16), LocalDate.of(2026, 12, 20),
                null, new BigDecimal("820.00"), new BigDecimal("3280.00"),
                ConditionStatus.OPTIMAL, null, RentalStatus.ACTIVE
        );
        when(reportService.getActiveRentalsReport())
                .thenReturn(new ActiveRentalsReportResponse(1, List.of(rental)));

        mockMvc.perform(get("/api/reports/active-rentals"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activeCount").value(1))
                .andExpect(jsonPath("$.rentals[0].vehiclePlate").value("GHI-303"));
    }

    @Test
    void getVehicleAvailabilityReport_debeRetornar200ConResumen() throws Exception {
        VehicleAvailabilityReportResponse response = new VehicleAvailabilityReportResponse(
                6, 4, 1, 1, List.of()
        );
        when(reportService.getVehicleAvailabilityReport()).thenReturn(response);

        mockMvc.perform(get("/api/reports/vehicle-availability"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalVehicles").value(6))
                .andExpect(jsonPath("$.availableCount").value(4))
                .andExpect(jsonPath("$.rentedCount").value(1))
                .andExpect(jsonPath("$.unavailableCount").value(1));
    }
}