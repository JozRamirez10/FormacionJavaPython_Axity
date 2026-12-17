package com.axity.renta_vehiculos.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.axity.renta_vehiculos.entities.Client;

public interface ClientRepository extends JpaRepository<Client, Long> {
    List<Client> findByFullNameContainingIgnoreCaseOrderByIdDesc(String fullName);
    List<Client> findAllByOrderByIdDesc();
}