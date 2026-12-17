package com.axity.renta_vehiculos.services;

import java.time.LocalDate;
import java.time.Period;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.axity.renta_vehiculos.dtos.requests.ClientRequest;
import com.axity.renta_vehiculos.dtos.responses.ClientResponse;
import com.axity.renta_vehiculos.entities.Client;
import com.axity.renta_vehiculos.exceptions.BusinessException;
import com.axity.renta_vehiculos.exceptions.ResourceNotFoundException;
import com.axity.renta_vehiculos.repositories.ClientRepository;
import com.axity.renta_vehiculos.repositories.RentalRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ClientService {

    private final ClientRepository clientRepository;
    private final RentalRepository rentalRepository;

    @Value("${app.business.min-client-age:18}")
    private int minClientAge;

    @Transactional(readOnly = true)
    public List<ClientResponse> findAll(String search) {
        List<Client> clients = (search != null && !search.isBlank())
                ? clientRepository.findByFullNameContainingIgnoreCaseOrderByIdDesc(search.trim())
                : clientRepository.findAllByOrderByIdDesc();

        return clients.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public ClientResponse findById(Long id) {
        Client client = clientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado con id: " + id));
        return toResponse(client);
    }

    @Transactional
    public ClientResponse create(ClientRequest request) {
        validateAge(request.birthDate());

        Client client = Client.builder()
                .fullName(request.fullName().trim())
                .address(request.address().trim())
                .birthDate(request.birthDate())
                .phoneNumber(request.phoneNumber().trim())
                .build();

        return toResponse(clientRepository.save(client));
    }

    @Transactional
    public ClientResponse update(Long id, ClientRequest request) {
        Client client = clientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado con id: " + id));

        validateAge(request.birthDate());

        client.setFullName(request.fullName().trim());
        client.setAddress(request.address().trim());
        client.setBirthDate(request.birthDate());
        client.setPhoneNumber(request.phoneNumber().trim());

        return toResponse(clientRepository.save(client));
    }

    @Transactional
    public void delete(Long id) {
        if (!clientRepository.existsById(id)) {
            throw new ResourceNotFoundException("Cliente no encontrado con id: " + id);
        }
        if (rentalRepository.existsByClientId(id)) {
            throw new BusinessException("No se puede eliminar el cliente porque tiene rentas registradas");
        }
        clientRepository.deleteById(id);
    }

    private void validateAge(LocalDate birthDate) {
        int age = Period.between(birthDate, LocalDate.now()).getYears();
        if (age < minClientAge) {
            throw new BusinessException("El cliente debe tener al menos " + minClientAge + " años");
        }
    }

    private ClientResponse toResponse(Client client) {
        return new ClientResponse(
                client.getId(),
                client.getFullName(),
                client.getAddress(),
                client.getBirthDate(),
                client.getPhoneNumber()
        );
    }
}