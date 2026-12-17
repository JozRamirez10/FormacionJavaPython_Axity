package com.axity.renta_vehiculos.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.axity.renta_vehiculos.dtos.requests.VehicleRequest;
import com.axity.renta_vehiculos.dtos.responses.VehicleResponse;
import com.axity.renta_vehiculos.entities.Vehicle;
import com.axity.renta_vehiculos.entities.VehicleCategory;
import com.axity.renta_vehiculos.enums.ConditionStatus;
import com.axity.renta_vehiculos.enums.VehicleStatus;
import com.axity.renta_vehiculos.exceptions.BusinessException;
import com.axity.renta_vehiculos.repositories.RentalRepository;
import com.axity.renta_vehiculos.repositories.VehicleCategoryRepository;
import com.axity.renta_vehiculos.repositories.VehicleRepository;

@ExtendWith(MockitoExtension.class)
class VehicleServiceTest {

    @Mock
    private VehicleRepository vehicleRepository;
    @Mock
    private VehicleCategoryRepository categoryRepository;
    @Mock
    private RentalRepository rentalRepository;

    @InjectMocks
    private VehicleService vehicleService;

    private VehicleCategory sedanCategory;

    @BeforeEach
    void setUp() {
        sedanCategory = VehicleCategory.builder()
                .id(2L)
                .name("Sedán")
                .build();
    }

    @Test
    void create_debeGuardarVehiculoConPlacaEnMayusculas() {
        VehicleRequest request = new VehicleRequest(
                "xyz-999", "Toyota", "Corolla", 2024, "Automático, A/C",
                2L, new BigDecimal("850.00"), null, null
        );

        when(vehicleRepository.existsByPlateNumberIgnoreCase("XYZ-999")).thenReturn(false);
        when(categoryRepository.findById(2L)).thenReturn(Optional.of(sedanCategory));
        when(vehicleRepository.save(any(Vehicle.class))).thenAnswer(inv -> {
            Vehicle v = inv.getArgument(0);
            v.setId(5L);
            return v;
        });

        VehicleResponse response = vehicleService.create(request);

        assertEquals("XYZ-999", response.plateNumber());
        assertEquals(VehicleStatus.AVAILABLE, response.status());
        assertEquals(ConditionStatus.OPTIMAL, response.conditionStatus());
    }

    @Test
    void create_debeRechazarPlacaDuplicada() {
        VehicleRequest request = new VehicleRequest(
                "ABC-101", "Nissan", "March", 2023, "Manual",
                2L, new BigDecimal("550.00"), null, null
        );

        when(vehicleRepository.existsByPlateNumberIgnoreCase("ABC-101")).thenReturn(true);

        assertThrows(BusinessException.class, () -> vehicleService.create(request));
        verify(vehicleRepository, never()).save(any());
    }

    @Test
    void create_debeRechazarVehiculoDisponibleConFallaMecanica() {
        VehicleRequest request = new VehicleRequest(
                "FAIL-001", "Mazda", "CX-5", 2022, "Automático",
                2L, new BigDecimal("1200.00"), VehicleStatus.AVAILABLE, ConditionStatus.MECHANICAL_FAILURE
        );

        when(vehicleRepository.existsByPlateNumberIgnoreCase("FAIL-001")).thenReturn(false);
        when(categoryRepository.findById(2L)).thenReturn(Optional.of(sedanCategory));

        assertThrows(BusinessException.class, () -> vehicleService.create(request));
    }

    @Test
    void delete_debeImpedirBorradoSiTieneRentas() {
        when(vehicleRepository.existsById(10L)).thenReturn(true);
        when(rentalRepository.existsByVehicleId(10L)).thenReturn(true);

        assertThrows(BusinessException.class, () -> vehicleService.delete(10L));
        verify(vehicleRepository, never()).deleteById(any());
    }
}