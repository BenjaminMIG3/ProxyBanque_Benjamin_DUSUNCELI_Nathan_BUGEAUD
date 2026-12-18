// Modification : Benjamin — 2026-12-18 12:04 — création de l'adapter JPA JpaAgenceAdapter
package com.proxibanque.si.infrastructure.persistence.jpa.agence;

import com.proxibanque.si.application.port.out.AgenceRepositoryPort;
import com.proxibanque.si.domain.agence.Agence;
import com.proxibanque.si.infrastructure.persistence.jpa.client.SpringDataClientRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
@Transactional
public class JpaAgenceAdapter implements AgenceRepositoryPort {

    private final SpringDataAgenceRepository agenceRepository;
    private final SpringDataClientRepository clientRepository;

    public JpaAgenceAdapter(SpringDataAgenceRepository agenceRepository,
                            SpringDataClientRepository clientRepository) {
        this.agenceRepository = agenceRepository;
        this.clientRepository = clientRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Agence> findAgence() {
        return agenceRepository.findAll().stream()
                .findFirst()
                .map(AgenceMapper::toDomain);
    }

    @Override
    public Agence save(Agence agence) {
        AgenceEntity entity = agenceRepository.findById(agence.getId())
                .orElseGet(() -> AgenceMapper.toNouvelleEntity(agence, clientRepository));
        AgenceMapper.mettreAJour(entity, agence, clientRepository);
        return AgenceMapper.toDomain(agenceRepository.save(entity));
    }
}
