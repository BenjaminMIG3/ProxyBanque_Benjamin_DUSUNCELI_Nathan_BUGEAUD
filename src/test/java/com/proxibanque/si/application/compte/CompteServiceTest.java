// Modification : Nathan — 2026-12-18 11:25 — création des tests du service comptes / cartes
// Modification : Nathan — 2026-12-18 11:30 — ajout du test compte clôturé à l'ouverture
// Modification : Nathan — 2026-12-18 11:35 — tests adaptés au statut ACTIF
package com.proxibanque.si.application.compte;

import com.proxibanque.si.application.FakeTransactionRunner;
import com.proxibanque.si.application.port.in.AssocierCarteCommand;
import com.proxibanque.si.application.port.out.CompteRepositoryPort;
import com.proxibanque.si.domain.carte.CarteBancaire;
import com.proxibanque.si.domain.carte.TypeCarte;
import com.proxibanque.si.domain.compte.Compte;
import com.proxibanque.si.domain.compte.CompteCourant;
import com.proxibanque.si.domain.compte.CompteDejaExistantException;
import com.proxibanque.si.domain.compte.CompteEpargne;
import com.proxibanque.si.domain.compte.CompteNonTrouveException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CompteServiceTest {

    private CompteRepositoryPort compteRepository;
    private CompteService service;
    private final UUID clientId = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        compteRepository = mock(CompteRepositoryPort.class);
        service = new CompteService(compteRepository, new FakeTransactionRunner());

        // save renvoie le compte qu'on lui donne
        when(compteRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        // aucun numéro n'existe déjà par défaut
        when(compteRepository.findByNumero(anyString())).thenReturn(Optional.empty());
    }

    @Test
    void ouvrirCompteCourantAvecLesValeursParDefaut() {
        when(compteRepository.findByClientId(clientId)).thenReturn(List.of());

        CompteCourant compte = service.ouvrirCompteCourant(clientId);

        assertThat(compte.getNumeroCompte()).hasSize(11);
        assertThat(compte.getAutorisationDecouvert()).isEqualByComparingTo("1000");
        assertThat(compte.getClientId()).isEqualTo(clientId);
    }

    @Test
    void pasDeuxComptesCourantsPourLeMemeClient() {
        when(compteRepository.findByClientId(clientId))
                .thenReturn(List.of(CompteCourant.ouvrir("11111111111", clientId)));

        assertThatThrownBy(() -> service.ouvrirCompteCourant(clientId))
                .isInstanceOf(CompteDejaExistantException.class);
    }

    @Test
    void unCompteCourantClotureNEmpechePasDEnOuvrirUnNouveau() {
        CompteCourant ancien = CompteCourant.ouvrir("11111111111", clientId);
        ancien.cloturer();
        when(compteRepository.findByClientId(clientId)).thenReturn(List.of(ancien));

        CompteCourant nouveau = service.ouvrirCompteCourant(clientId);

        assertThat(nouveau.estActif()).isTrue();
    }

    @Test
    void unCompteCourantNEmpechePasDOuvrirUnEpargne() {
        when(compteRepository.findByClientId(clientId))
                .thenReturn(List.of(CompteCourant.ouvrir("11111111111", clientId)));

        CompteEpargne compte = service.ouvrirCompteEpargne(clientId);

        assertThat(compte.getTauxRemuneration()).isEqualByComparingTo("0.03");
    }

    @Test
    void modifierDecouvertSurUnCompteCourant() {
        CompteCourant courant = CompteCourant.ouvrir("11111111111", clientId);
        when(compteRepository.findByNumero("11111111111")).thenReturn(Optional.of(courant));

        service.modifierDecouvert("11111111111", new BigDecimal("3000"));

        assertThat(courant.getAutorisationDecouvert()).isEqualByComparingTo("3000");
    }

    @Test
    void modifierDecouvertSurUnEpargneEstRefuse() {
        Compte epargne = CompteEpargne.ouvrir("22222222222", clientId);
        when(compteRepository.findByNumero("22222222222")).thenReturn(Optional.of(epargne));

        assertThatThrownBy(() -> service.modifierDecouvert("22222222222", new BigDecimal("3000")))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void associerCarteAjouteUneCarteActiveAuCompte() {
        CompteCourant courant = CompteCourant.ouvrir("11111111111", clientId);
        when(compteRepository.findByNumero("11111111111")).thenReturn(Optional.of(courant));

        CarteBancaire carte = service.associerCarte("11111111111", new AssocierCarteCommand(TypeCarte.VISA_PREMIER));

        assertThat(carte.estActive()).isTrue();
        assertThat(carte.getNumeroCarte()).hasSize(16);
        assertThat(courant.getCartes()).containsExactly(carte);
    }

    @Test
    void associerCarteSurCompteInconnu() {
        assertThatThrownBy(() -> service.associerCarte("00000000000", new AssocierCarteCommand(TypeCarte.VISA_ELECTRON)))
                .isInstanceOf(CompteNonTrouveException.class);
    }
}
