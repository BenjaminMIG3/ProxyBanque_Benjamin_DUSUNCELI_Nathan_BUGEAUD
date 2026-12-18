// Modification : Benjamin — 2026-12-18 12:07 — création des tests de AgenceDataSeeder
package com.proxibanque.si.infrastructure.config;

import com.proxibanque.si.application.port.out.AgenceRepositoryPort;
import com.proxibanque.si.domain.agence.Agence;
import com.proxibanque.si.domain.agence.Gerant;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AgenceDataSeederTest {

    @Mock
    private AgenceRepositoryPort agenceRepository;

    @Test
    void devraitSeederAgenceConseillersEtClientsSiBaseVide() {
        when(agenceRepository.findAgence()).thenReturn(Optional.empty());
        AgenceDataSeeder seeder = new AgenceDataSeeder(agenceRepository);

        seeder.run(null);

        ArgumentCaptor<Agence> captor = ArgumentCaptor.forClass(Agence.class);
        verify(agenceRepository).save(captor.capture());
        Agence agence = captor.getValue();
        assertThat(agence.getId()).isEqualTo("AG001");
        assertThat(agence.getConseillers()).hasSize(2);
        assertThat(agence.getConseillers().get(0).getClients()).hasSize(2);
        assertThat(agence.getConseillers().get(1).getClients()).hasSize(2);
    }

    @Test
    void neDevraitRienFaireSiAgenceDejaPresente() {
        Agence existante = new Agence("AG001", LocalDate.now(), new Gerant(UUID.randomUUID(), "Dupont", "Jean"));
        when(agenceRepository.findAgence()).thenReturn(Optional.of(existante));
        AgenceDataSeeder seeder = new AgenceDataSeeder(agenceRepository);

        seeder.run(null);

        verify(agenceRepository, never()).save(any());
    }
}
