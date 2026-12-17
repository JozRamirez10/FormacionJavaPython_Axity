package com.axity.renta_vehiculos.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import com.axity.renta_vehiculos.dtos.responses.ActiveRentalsReportResponse;
import com.axity.renta_vehiculos.dtos.responses.RentalResponse;
import com.axity.renta_vehiculos.dtos.responses.RentalsReportResponse;
import com.axity.renta_vehiculos.dtos.responses.VehicleAvailabilityReportResponse;
import com.axity.renta_vehiculos.dtos.responses.VehicleResponse;
import com.axity.renta_vehiculos.entities.Rental;
import com.axity.renta_vehiculos.entities.Vehicle;
import com.axity.renta_vehiculos.enums.ConditionStatus;
import com.axity.renta_vehiculos.enums.RentalStatus;
import com.axity.renta_vehiculos.enums.VehicleStatus;
import com.axity.renta_vehiculos.repositories.RentalRepository;
import com.axity.renta_vehiculos.repositories.VehicleRepository;

@ExtendWith(MockitoExtension.class)
class ReportServiceTest {

    @Mock
    private RentalRepository rentalRepository;
    @Mock
    private VehicleRepository vehicleRepository;
    @Mock
    private RentalService rentalService;
    @Mock
    private VehicleService vehicleService;

    @InjectMocks
    private ReportService reportService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(reportService, "currency", "MXN");
    }

    @Test
    void getRentalsReport_debeFiltrarPorFechasYSumarIngresos() {
        Rental rentalEnRango = Rental.builder()
                .id(1L)
                .startDate(LocalDate.of(2026, 12, 10))
                .build();
        Rental rentalFueraDeRango = Rental.builder()
                .id(2L)
                .startDate(LocalDate.of(2026, 11, 15))
                .build();

        RentalResponse responseEnRango = new RentalResponse(
                1L, 1L, "Alejandro Torres", 1L, "ABC-101", "Nissan March (2023)",
                1L, "Carlos Mendoza", LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 13),
                LocalDate.of(2026, 12, 13), new BigDecimal("550.00"), new BigDecimal("1650.00"),
                ConditionStatus.OPTIMAL, ConditionStatus.OPTIMAL, RentalStatus.COMPLETED
        );

        when(rentalRepository.findAllByOrderByStartDateDescIdDesc())
                .thenReturn(List.of(rentalEnRango, rentalFueraDeRango));
        when(rentalService.toResponse(rentalEnRango)).thenReturn(responseEnRango);

        RentalsReportResponse report = reportService.getRentalsReport(
                LocalDate.of(2026, 12, 1),
                LocalDate.of(2026, 12, 31)
        );

        assertEquals(1, report.totalRentals());
        assertEquals(new BigDecimal("1650.00"), report.totalRevenue());
        assertEquals("MXN", report.currency());
        assertEquals(1, report.rentals().size());
    }

    @Test
    void getActiveRentalsReport_debeRetornarRentasActivasYConteo() {
        Rental activeRental = Rental.builder().id(2L).status(RentalStatus.ACTIVE).build();
        RentalResponse activeResponse = new RentalResponse(
                2L, 3L, "Roberto Díaz", 3L, "GHI-303", "Volkswagen Jetta (2024)",
                1L, "Carlos Mendoza", LocalDate.of(2026, 12, 16), LocalDate.of(2026, 12, 20),
                null, new BigDecimal("820.00"), new BigDecimal("3280.00"),
                ConditionStatus.OPTIMAL, null, RentalStatus.ACTIVE
        );

        when(rentalRepository.findByStatusOrderByStartDateDescIdDesc(RentalStatus.ACTIVE))
                .thenReturn(List.of(activeRental));
        when(rentalService.toResponse(activeRental)).thenReturn(activeResponse);

        ActiveRentalsReportResponse report = reportService.getActiveRentalsReport();

        assertEquals(1, report.activeCount());
        assertEquals(RentalStatus.ACTIVE, report.rentals().getFirst().status());
    }

    @Test
    void getVehicleAvailabilityReport_debeRetornarResumenDeFlotilla() {
        Vehicle v1 = Vehicle.builder().id(1L).status(VehicleStatus.AVAILABLE).build();
        Vehicle v2 = Vehicle.builder().id(2L).status(VehicleStatus.RENTED).build();

        VehicleResponse r1 = new VehicleResponse(
                1L, "ABC-101", "Nissan", "March", 2023, "Manual, A/C",
                1L, "Económico", new BigDecimal("550.00"), VehicleStatus.AVAILABLE, ConditionStatus.OPTIMAL
        );
        VehicleResponse r2 = new VehicleResponse(
                2L, "GHI-303", "Volkswagen", "Jetta", 2024, "Automático, A/C",
                2L, "Sedán", new BigDecimal("820.00"), VehicleStatus.RENTED, ConditionStatus.OPTIMAL
        );

        when(vehicleRepository.findAllByOrderByIdDesc()).thenReturn(List.of(v1, v2));
        when(vehicleService.toResponse(v1)).thenReturn(r1);
        when(vehicleService.toResponse(v2)).thenReturn(r2);
        when(vehicleRepository.countByStatus(VehicleStatus.AVAILABLE)).thenReturn(1L);
        when(vehicleRepository.countByStatus(VehicleStatus.RENTED)).thenReturn(1L);
        when(vehicleRepository.countByStatus(VehicleStatus.UNAVAILABLE)).thenReturn(0L);

        VehicleAvailabilityReportResponse report = reportService.getVehicleAvailabilityReport();

        assertEquals(2, report.totalVehicles());
        assertEquals(1, report.availableCount());
        assertEquals(1, report.rentedCount());
        assertEquals(0, report.unavailableCount());
        assertEquals(2, report.vehicles().size());
    }
}