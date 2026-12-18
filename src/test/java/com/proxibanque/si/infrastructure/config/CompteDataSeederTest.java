// Modification : Nathan — 2026-12-18 12:10 — création des tests de CompteDataSeeder
package com.proxibanque.si.infrastructure.config;

import com.proxibanque.si.application.FakeTransactionRunner;
import com.proxibanque.si.application.port.in.GererCompteUseCase;
import com.proxibanque.si.application.port.out.ClientRepositoryPort;
import com.proxibanque.si.application.port.out.CompteRepositoryPort;
import com.proxibanque.si.domain.client.Client;
import com.proxibanque.si.domain.compte.Compte;
import com.proxibanque.si.domain.compte.CompteCourant;
import com.proxibanque.si.domain.compte.CompteEpargne;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CompteDataSeederTest {

    private ClientRepositoryPort clientRepository;
    private CompteRepositoryPort compteRepository;
    private GererCompteUseCase gererCompte;
    private CompteDataSeeder seeder;

    private final List<Client> clients = List.of(
            Client.creer("Durand", "Alice", "10 rue de la Paix", "75002", "Paris", "0611223344"),
            Client.creer("Bernard", "Luc", "5 avenue Victor Hugo", "69002", "Lyon", "0622334455"),
            Client.creer("Moreau", "Sophie", "18 boulevard Haussmann", "75009", "Paris", "0633445566"),
            Client.creer("Petit", "Marc", "3 place Bellecour", "69002", "Lyon", "0644556677"));

    @BeforeEach
    void setUp() {
        clientRepository = mock(ClientRepositoryPort.class);
        compteRepository = mock(CompteRepositoryPort.class);
        gererCompte = mock(GererCompteUseCase.class);
        seeder = new CompteDataSeeder(clientRepository, compteRepository, gererCompte, new FakeTransactionRunner());

        when(clientRepository.findAll()).thenReturn(clients);
        // le use case renvoie de vrais comptes, avec un numéro au hasard
        when(gererCompte.ouvrirCompteCourant(any())).thenAnswer(inv ->
                CompteCourant.ouvrir(UUID.randomUUID().toString().substring(0, 11), inv.getArgument(0)));
        when(gererCompte.ouvrirCompteEpargne(any())).thenAnswer(inv ->
                CompteEpargne.ouvrir(UUID.randomUUID().toString().substring(0, 11), inv.getArgument(0)));
    }

    @Test
    void creeLesComptesEtCartesDesClients() {
        when(compteRepository.findByClientId(any())).thenReturn(List.of());

        seeder.run(null);

        verify(gererCompte, times(4)).ouvrirCompteCourant(any());
        verify(gererCompte, times(2)).ouvrirCompteEpargne(any());
        verify(gererCompte, times(4)).associerCarte(anyString(), any());
    }

    @Test
    void leDernierClientEstADecouvertPourLAudit() {
        when(compteRepository.findByClientId(any())).thenReturn(List.of());

        seeder.run(null);

        ArgumentCaptor<Compte> captor = ArgumentCaptor.forClass(Compte.class);
        verify(compteRepository, atLeastOnce()).save(captor.capture());
        assertThat(captor.getAllValues())
                .filteredOn(compte -> compte.getClientId().equals(clients.get(3).getId()))
                .singleElement()
                .satisfies(compte -> assertThat(compte.getSolde()).isEqualByComparingTo("-6000"));
    }

    @Test
    void neFaitRienSiLesComptesExistentDeja() {
        when(compteRepository.findByClientId(clients.get(0).getId()))
                .thenReturn(List.of(CompteCourant.ouvrir("11111111111", clients.get(0).getId())));

        seeder.run(null);

        verify(gererCompte, never()).ouvrirCompteCourant(any());
        verify(compteRepository, never()).save(any());
    }
}
