package com.axity.renta_vehiculos.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import com.axity.renta_vehiculos.dtos.requests.ClientRequest;
import com.axity.renta_vehiculos.dtos.responses.ClientResponse;
import com.axity.renta_vehiculos.entities.Client;
import com.axity.renta_vehiculos.exceptions.BusinessException;
import com.axity.renta_vehiculos.repositories.ClientRepository;
import com.axity.renta_vehiculos.repositories.RentalRepository;

@ExtendWith(MockitoExtension.class)
class ClientServiceTest {

    @Mock
    private ClientRepository clientRepository;
    @Mock
    private RentalRepository rentalRepository;

    @InjectMocks
    private ClientService clientService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(clientService, "minClientAge", 18);
    }

    @Test
    void create_debeGuardarClienteMayorDeEdad() {
        ClientRequest request = new ClientRequest(
                "Mariana Gómez", "Calle Reforma 220", LocalDate.of(1995, 6, 10), "5534567890"
        );

        when(clientRepository.save(any(Client.class))).thenAnswer(inv -> {
            Client c = inv.getArgument(0);
            c.setId(1L);
            return c;
        });

        ClientResponse response = clientService.create(request);

        assertEquals(1L, response.id());
        assertEquals("Mariana Gómez", response.fullName());
    }

    @Test
    void create_debeRechazarMenorDeEdad() {
        ClientRequest request = new ClientRequest(
                "Juan Menor", "Calle 1", LocalDate.now().minusYears(16), "5500000000"
        );

        assertThrows(BusinessException.class, () -> clientService.create(request));
        verify(clientRepository, never()).save(any());
    }

    @Test
    void delete_debeImpedirBorradoSiTieneRentas() {
        when(clientRepository.existsById(1L)).thenReturn(true);
        when(rentalRepository.existsByClientId(1L)).thenReturn(true);

        assertThrows(BusinessException.class, () -> clientService.delete(1L));
        verify(clientRepository, never()).deleteById(any());
    }
}