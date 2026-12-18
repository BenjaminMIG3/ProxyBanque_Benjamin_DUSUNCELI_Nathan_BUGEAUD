// Modification : Nathan — 2026-12-18 11:25 — création des tests du service de virement
package com.proxibanque.si.application.virement;

import com.proxibanque.si.application.FakeTransactionRunner;
import com.proxibanque.si.application.port.in.VirementCommand;
import com.proxibanque.si.application.port.out.CompteRepositoryPort;
import com.proxibanque.si.domain.compte.CompteCourant;
import com.proxibanque.si.domain.compte.CompteEpargne;
import com.proxibanque.si.domain.compte.CompteNonTrouveException;
import com.proxibanque.si.domain.compte.SoldeInsuffisantException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class VirementServiceTest {

    private CompteRepositoryPort compteRepository;
    private VirementService service;

    private CompteCourant courant;
    private CompteEpargne epargne;

    @BeforeEach
    void setUp() {
        compteRepository = mock(CompteRepositoryPort.class);
        service = new VirementService(compteRepository, new FakeTransactionRunner());

        UUID clientId = UUID.randomUUID();
        courant = CompteCourant.ouvrir("11111111111", clientId);
        courant.crediter(new BigDecimal("500"));
        epargne = CompteEpargne.ouvrir("22222222222", clientId);

        when(compteRepository.findByNumero("11111111111")).thenReturn(Optional.of(courant));
        when(compteRepository.findByNumero("22222222222")).thenReturn(Optional.of(epargne));
    }

    @Test
    void virementOkDebiteLaSourceEtCrediteLaDestination() {
        service.effectuerVirement(new VirementCommand("11111111111", "22222222222", new BigDecimal("200")));

        assertThat(courant.getSolde()).isEqualByComparingTo("300");
        assertThat(epargne.getSolde()).isEqualByComparingTo("200");
        verify(compteRepository).save(courant);
        verify(compteRepository).save(epargne);
    }

    @Test
    void soldeInsuffisantRienNEstSauvegarde() {
        // depuis l'épargne (solde 0) : pas de découvert possible
        assertThatThrownBy(() -> service.effectuerVirement(
                new VirementCommand("22222222222", "11111111111", new BigDecimal("50"))))
                .isInstanceOf(SoldeInsuffisantException.class);

        assertThat(courant.getSolde()).isEqualByComparingTo("500");
        verify(compteRepository, never()).save(any());
    }

    @Test
    void compteInconnuDonneCompteNonTrouve() {
        when(compteRepository.findByNumero("99999999999")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.effectuerVirement(
                new VirementCommand("11111111111", "99999999999", new BigDecimal("50"))))
                .isInstanceOf(CompteNonTrouveException.class);
    }

    @Test
    void virementVersLeMemeCompteRefuse() {
        assertThatThrownBy(() -> service.effectuerVirement(
                new VirementCommand("11111111111", "11111111111", new BigDecimal("50"))))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
