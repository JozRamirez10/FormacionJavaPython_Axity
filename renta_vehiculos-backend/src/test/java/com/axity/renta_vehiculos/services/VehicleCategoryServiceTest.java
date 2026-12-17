package com.axity.renta_vehiculos.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;

import com.axity.renta_vehiculos.dtos.responses.CategoryResponse;
import com.axity.renta_vehiculos.entities.VehicleCategory;
import com.axity.renta_vehiculos.repositories.VehicleCategoryRepository;

@ExtendWith(MockitoExtension.class)
class VehicleCategoryServiceTest {

    @Mock
    private VehicleCategoryRepository categoryRepository;

    @InjectMocks
    private VehicleCategoryService categoryService;

    @Test
    void findAll_debeRetornarCategoriasOrdenadasPorId() {
        List<VehicleCategory> categories = List.of(
                VehicleCategory.builder().id(1L).name("Económico").description("Compactos").build(),
                VehicleCategory.builder().id(2L).name("Sedán").description("Medianos").build()
        );

        when(categoryRepository.findAll(Sort.by("id"))).thenReturn(categories);

        List<CategoryResponse> result = categoryService.findAll();

        assertEquals(2, result.size());
        assertEquals("Económico", result.get(0).name());
        assertEquals("Sedán", result.get(1).name());
    }

    @Test
    void findAll_cuandoNoHayCategoriasDebeRetornarListaVacia() {
        when(categoryRepository.findAll(Sort.by("id"))).thenReturn(List.of());

        List<CategoryResponse> result = categoryService.findAll();

        assertTrue(result.isEmpty());
    }
}