// Modification : Benjamin — 2026-12-18 12:04 — création de l'adapter JPA JpaClientAdapter
package com.proxibanque.si.infrastructure.persistence.jpa.client;

import com.proxibanque.si.application.port.out.ClientRepositoryPort;
import com.proxibanque.si.domain.client.Client;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@Transactional
public class JpaClientAdapter implements ClientRepositoryPort {

    private final SpringDataClientRepository repository;

    public JpaClientAdapter(SpringDataClientRepository repository) {
        this.repository = repository;
    }

    @Override
    public Client save(Client client) {
        ClientEntity entity = repository.findById(client.getId())
                .orElseGet(() -> ClientMapper.toNouvelleEntity(client));
        ClientMapper.mettreAJour(entity, client);
        return ClientMapper.toDomain(repository.save(entity));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Client> findById(UUID clientId) {
        return repository.findById(clientId).map(ClientMapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Client> findAll() {
        return repository.findAll().stream()
                .map(ClientMapper::toDomain)
                .toList();
    }
}
