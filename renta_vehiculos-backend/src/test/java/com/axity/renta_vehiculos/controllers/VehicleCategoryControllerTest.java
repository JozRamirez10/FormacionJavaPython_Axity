package com.axity.renta_vehiculos.controllers;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.axity.renta_vehiculos.dtos.responses.CategoryResponse;
import com.axity.renta_vehiculos.exceptions.GlobalExceptionHandler;
import com.axity.renta_vehiculos.services.VehicleCategoryService;

@ExtendWith(MockitoExtension.class)
class VehicleCategoryControllerTest {

    private MockMvc mockMvc;

    @Mock
    private VehicleCategoryService categoryService;

    @InjectMocks
    private VehicleCategoryController categoryController;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(categoryController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void findAll_debeRetornar200ConListaDeCategorias() throws Exception {
        when(categoryService.findAll()).thenReturn(List.of(
                new CategoryResponse(1L, "Económico", "Autos compactos"),
                new CategoryResponse(2L, "SUV", "Camionetas amplias")
        ));

        mockMvc.perform(get("/api/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Económico"))
                .andExpect(jsonPath("$[1].name").value("SUV"));
    }
}