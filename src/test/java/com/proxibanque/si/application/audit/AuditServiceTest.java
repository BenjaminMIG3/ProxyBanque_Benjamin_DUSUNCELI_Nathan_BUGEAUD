// Modification : Benjamin — 2026-12-18 11:40 — création des tests unitaires de AuditService
package com.proxibanque.si.application.audit;

import com.proxibanque.si.application.FakeTransactionRunner;
import com.proxibanque.si.application.port.out.AgenceRepositoryPort;
import com.proxibanque.si.application.port.out.ClientRepositoryPort;
import com.proxibanque.si.application.port.out.CompteRepositoryPort;
import com.proxibanque.si.domain.agence.Agence;
import com.proxibanque.si.domain.agence.AgenceNonTrouveeException;
import com.proxibanque.si.domain.agence.Gerant;
import com.proxibanque.si.domain.audit.AnomalieAudit;
import com.proxibanque.si.domain.audit.RapportAudit;
import com.proxibanque.si.domain.client.Client;
import com.proxibanque.si.domain.compte.CompteCourant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuditServiceTest {

    @Mock
    private AgenceRepositoryPort agenceRepository;
    @Mock
    private ClientRepositoryPort clientRepository;
    @Mock
    private CompteRepositoryPort compteRepository;

    private AuditService service;

    @BeforeEach
    void setUp() {
        service = new AuditService(
                agenceRepository,
                clientRepository,
                compteRepository,
                new FakeTransactionRunner()
        );
    }

    @Test
    void devraitSignalerAnomaliesAuDelaDesSeuils() {
        Agence agence = new Agence("AG001", LocalDate.now(), new Gerant(UUID.randomUUID(), "Dupont", "Jean"));
        Client client = Client.creer("Durand", "Alice", "10 rue Paix", "75002", "Paris", "0611223344");
        CompteCourant compteParticulier = CompteCourant.ouvrir("CC-001", client.getId());
        compteParticulier.modifierDecouvert(new BigDecimal("10000"));
        compteParticulier.debiter(new BigDecimal("6000"));

        CompteCourant compteEntreprise = CompteCourant.ouvrir("CC-002", client.getId());
        compteEntreprise.modifierDecouvert(new BigDecimal("60000"));
        compteEntreprise.debiter(new BigDecimal("55000"));

        when(agenceRepository.findAgence()).thenReturn(Optional.of(agence));
        when(clientRepository.findAll()).thenReturn(List.of(client));
        when(compteRepository.findByClientId(client.getId())).thenReturn(List.of(compteParticulier, compteEntreprise));

        RapportAudit rapport = service.auditerAgence();

        assertThat(rapport.isConforme()).isFalse();
        assertThat(rapport.getAnomalies()).containsExactly(
                new AnomalieAudit("CC-001", new BigDecimal("-6000"), RapportAudit.SEUIL_PARTICULIER),
                new AnomalieAudit("CC-002", new BigDecimal("-55000"), RapportAudit.SEUIL_ENTREPRISE)
        );
    }

    @Test
    void devraitEtreConformeSiAucunCompteSousSeuil() {
        Agence agence = new Agence("AG001", LocalDate.now(), new Gerant(UUID.randomUUID(), "Dupont", "Jean"));
        Client client = Client.creer("Durand", "Alice", "10 rue Paix", "75002", "Paris", "0611223344");
        CompteCourant compte = CompteCourant.ouvrir("CC-001", client.getId());
        compte.crediter(new BigDecimal("1000"));

        when(agenceRepository.findAgence()).thenReturn(Optional.of(agence));
        when(clientRepository.findAll()).thenReturn(List.of(client));
        when(compteRepository.findByClientId(client.getId())).thenReturn(List.of(compte));

        RapportAudit rapport = service.auditerAgence();

        assertThat(rapport.isConforme()).isTrue();
    }

    @Test
    void devraitLeverExceptionSiAgenceAbsente() {
        when(agenceRepository.findAgence()).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.auditerAgence())
                .isInstanceOf(AgenceNonTrouveeException.class);
    }
}
