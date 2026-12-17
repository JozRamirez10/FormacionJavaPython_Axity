package com.axity.renta_vehiculos.controllers;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.axity.renta_vehiculos.dtos.requests.VehicleRequest;
import com.axity.renta_vehiculos.dtos.responses.VehicleResponse;
import com.axity.renta_vehiculos.enums.ConditionStatus;
import com.axity.renta_vehiculos.enums.VehicleStatus;
import com.axity.renta_vehiculos.exceptions.GlobalExceptionHandler;
import com.axity.renta_vehiculos.exceptions.ResourceNotFoundException;
import com.axity.renta_vehiculos.services.VehicleService;

@ExtendWith(MockitoExtension.class)
class VehicleControllerTest {

    private MockMvc mockMvc;

    @Mock
    private VehicleService vehicleService;

    @InjectMocks
    private VehicleController vehicleController;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(vehicleController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void findAvailable_debeRetornarListaDeVehiculosDisponibles() throws Exception {
        VehicleResponse vehicle = new VehicleResponse(
                1L, "ABC-101", "Nissan", "March", 2023, "Manual, A/C",
                1L, "Económico", new BigDecimal("550.00"),
                VehicleStatus.AVAILABLE, ConditionStatus.OPTIMAL
        );
        when(vehicleService.findAvailable(null)).thenReturn(List.of(vehicle));

        mockMvc.perform(get("/api/vehicles/available"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].plateNumber").value("ABC-101"))
                .andExpect(jsonPath("$[0].status").value("AVAILABLE"));
    }

    @Test
    void create_conDatosValidosDebeRetornar201() throws Exception {
        VehicleResponse response = new VehicleResponse(
                5L, "XYZ-999", "Toyota", "Corolla", 2024, "Automático, A/C",
                2L, "Sedán", new BigDecimal("850.00"),
                VehicleStatus.AVAILABLE, ConditionStatus.OPTIMAL
        );
        when(vehicleService.create(any(VehicleRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/vehicles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "plateNumber": "XYZ-999",
                                  "brand": "Toyota",
                                  "model": "Corolla",
                                  "modelYear": 2024,
                                  "features": "Automático, A/C",
                                  "categoryId": 2,
                                  "dailyRate": 850.00
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.plateNumber").value("XYZ-999"));
    }

    @Test
    void findById_cuandoNoExisteDebeRetornar404() throws Exception {
        when(vehicleService.findById(99L))
                .thenThrow(new ResourceNotFoundException("Vehículo no encontrado con id: 99"));

        mockMvc.perform(get("/api/vehicles/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }
}