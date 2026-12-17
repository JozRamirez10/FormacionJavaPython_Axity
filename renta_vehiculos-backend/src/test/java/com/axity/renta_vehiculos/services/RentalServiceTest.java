package com.axity.renta_vehiculos.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import com.axity.renta_vehiculos.dtos.requests.CreateRentalRequest;
import com.axity.renta_vehiculos.dtos.requests.ReturnRentalRequest;
import com.axity.renta_vehiculos.dtos.responses.RentalResponse;
import com.axity.renta_vehiculos.entities.Client;
import com.axity.renta_vehiculos.entities.Employee;
import com.axity.renta_vehiculos.entities.Rental;
import com.axity.renta_vehiculos.entities.Vehicle;
import com.axity.renta_vehiculos.entities.VehicleCategory;
import com.axity.renta_vehiculos.enums.ConditionStatus;
import com.axity.renta_vehiculos.enums.RentalStatus;
import com.axity.renta_vehiculos.enums.Role;
import com.axity.renta_vehiculos.enums.VehicleStatus;
import com.axity.renta_vehiculos.exceptions.BusinessException;
import com.axity.renta_vehiculos.repositories.ClientRepository;
import com.axity.renta_vehiculos.repositories.EmployeeRepository;
import com.axity.renta_vehiculos.repositories.RentalRepository;
import com.axity.renta_vehiculos.repositories.VehicleRepository;

@ExtendWith(MockitoExtension.class)
class RentalServiceTest {

    @Mock
    private RentalRepository rentalRepository;
    @Mock
    private ClientRepository clientRepository;
    @Mock
    private VehicleRepository vehicleRepository;
    @Mock
    private EmployeeRepository employeeRepository;

    @InjectMocks
    private RentalService rentalService;

    private Client client;
    private Vehicle vehicle;
    private Employee employee;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(rentalService, "maxRentalDays", 30);

        client = Client.builder()
                .id(1L)
                .fullName("Alejandro Torres")
                .address("Av. Insurgentes 1450")
                .birthDate(LocalDate.of(1990, 3, 18))
                .phoneNumber("5523456789")
                .build();

        VehicleCategory category = VehicleCategory.builder()
                .id(1L)
                .name("Económico")
                .build();

        vehicle = Vehicle.builder()
                .id(10L)
                .plateNumber("ABC-101")
                .brand("Nissan")
                .model("March")
                .modelYear(2023)
                .features("Manual, A/C")
                .category(category)
                .dailyRate(new BigDecimal("550.00"))
                .status(VehicleStatus.AVAILABLE)
                .conditionStatus(ConditionStatus.OPTIMAL)
                .build();

        employee = Employee.builder()
                .id(1L)
                .employeeNumber("EMP-001")
                .fullName("Carlos Mendoza")
                .role(Role.EMPLOYEE)
                .build();
    }

    @Test
    void createRental_debeCalcularTotalYMarcarVehiculoComoRentado() {
        LocalDate start = LocalDate.now();
        LocalDate end = start.plusDays(3);
        CreateRentalRequest request = new CreateRentalRequest(1L, 10L, start, end);

        when(clientRepository.findById(1L)).thenReturn(Optional.of(client));
        when(vehicleRepository.findById(10L)).thenReturn(Optional.of(vehicle));
        when(employeeRepository.findByEmployeeNumber("EMP-001")).thenReturn(Optional.of(employee));
        when(rentalRepository.existsByVehicleIdAndStatus(10L, RentalStatus.ACTIVE)).thenReturn(false);
        when(rentalRepository.save(any(Rental.class))).thenAnswer(inv -> {
            Rental r = inv.getArgument(0);
            r.setId(100L);
            return r;
        });

        RentalResponse response = rentalService.createRental(request, "EMP-001");

        assertEquals(new BigDecimal("1650.00"), response.totalAmount());
        assertEquals(RentalStatus.ACTIVE, response.status());
        assertEquals(ConditionStatus.OPTIMAL, response.initialCondition());
        assertEquals(VehicleStatus.RENTED, vehicle.getStatus());
        verify(vehicleRepository).save(vehicle);
    }

    @Test
    void createRental_debeRechazarVehiculoConFallaMecanica() {
        vehicle.setConditionStatus(ConditionStatus.MECHANICAL_FAILURE);
        vehicle.setStatus(VehicleStatus.UNAVAILABLE);

        CreateRentalRequest request = new CreateRentalRequest(1L, 10L, LocalDate.now(), LocalDate.now().plusDays(2));

        when(clientRepository.findById(1L)).thenReturn(Optional.of(client));
        when(vehicleRepository.findById(10L)).thenReturn(Optional.of(vehicle));
        when(employeeRepository.findByEmployeeNumber("EMP-001")).thenReturn(Optional.of(employee));

        assertThrows(BusinessException.class, () -> rentalService.createRental(request, "EMP-001"));
        verify(rentalRepository, never()).save(any());
    }

    @Test
    void createRental_debeRechazarVehiculoNoDisponible() {
        vehicle.setStatus(VehicleStatus.RENTED);

        CreateRentalRequest request = new CreateRentalRequest(1L, 10L, LocalDate.now(), LocalDate.now().plusDays(2));

        when(clientRepository.findById(1L)).thenReturn(Optional.of(client));
        when(vehicleRepository.findById(10L)).thenReturn(Optional.of(vehicle));
        when(employeeRepository.findByEmployeeNumber("EMP-001")).thenReturn(Optional.of(employee));

        assertThrows(BusinessException.class, () -> rentalService.createRental(request, "EMP-001"));
        verify(rentalRepository, never()).save(any());
    }

    @Test
    void createRental_debeRechazarFechasInvalidasOExcesoDeDias() {
        LocalDate today = LocalDate.now();
        CreateRentalRequest fechasInvertidas = new CreateRentalRequest(1L, 10L, today, today.minusDays(1));
        CreateRentalRequest demasiadosDias = new CreateRentalRequest(1L, 10L, today, today.plusDays(35));

        assertThrows(BusinessException.class, () -> rentalService.createRental(fechasInvertidas, "EMP-001"));
        assertThrows(BusinessException.class, () -> rentalService.createRental(demasiadosDias, "EMP-001"));
    }

    @Test
    void registerReturn_enEstadoOptimoDebeLiberarVehiculo() {
        vehicle.setStatus(VehicleStatus.RENTED);
        Rental activeRental = Rental.builder()
                .id(100L)
                .client(client)
                .vehicle(vehicle)
                .employee(employee)
                .startDate(LocalDate.now().minusDays(2))
                .endDate(LocalDate.now())
                .dailyRate(vehicle.getDailyRate())
                .totalAmount(new BigDecimal("1100.00"))
                .initialCondition(ConditionStatus.OPTIMAL)
                .status(RentalStatus.ACTIVE)
                .build();

        ReturnRentalRequest request = new ReturnRentalRequest(LocalDate.now(), ConditionStatus.OPTIMAL);

        when(rentalRepository.findById(100L)).thenReturn(Optional.of(activeRental));
        when(rentalRepository.save(any(Rental.class))).thenAnswer(inv -> inv.getArgument(0));

        RentalResponse response = rentalService.registerReturn(100L, request);

        assertEquals(RentalStatus.COMPLETED, response.status());
        assertEquals(ConditionStatus.OPTIMAL, response.returnCondition());
        assertEquals(VehicleStatus.AVAILABLE, vehicle.getStatus());
        verify(vehicleRepository).save(vehicle);
    }

    @Test
    void registerReturn_conFallaMecanicaDebeDejarVehiculoNoDisponible() {
        vehicle.setStatus(VehicleStatus.RENTED);
        Rental activeRental = Rental.builder()
                .id(100L)
                .client(client)
                .vehicle(vehicle)
                .employee(employee)
                .startDate(LocalDate.now().minusDays(2))
                .endDate(LocalDate.now())
                .dailyRate(vehicle.getDailyRate())
                .totalAmount(new BigDecimal("1100.00"))
                .initialCondition(ConditionStatus.OPTIMAL)
                .status(RentalStatus.ACTIVE)
                .build();

        ReturnRentalRequest request = new ReturnRentalRequest(LocalDate.now(), ConditionStatus.MECHANICAL_FAILURE);

        when(rentalRepository.findById(100L)).thenReturn(Optional.of(activeRental));
        when(rentalRepository.save(any(Rental.class))).thenAnswer(inv -> inv.getArgument(0));

        RentalResponse response = rentalService.registerReturn(100L, request);

        assertEquals(RentalStatus.COMPLETED, response.status());
        assertEquals(VehicleStatus.UNAVAILABLE, vehicle.getStatus());
        assertEquals(ConditionStatus.MECHANICAL_FAILURE, vehicle.getConditionStatus());
    }
}