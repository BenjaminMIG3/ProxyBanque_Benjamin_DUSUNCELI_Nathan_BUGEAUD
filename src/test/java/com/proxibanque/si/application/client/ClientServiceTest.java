// Modification : Benjamin — 2026-12-18 11:40 — création des tests unitaires de ClientService
// Modification : Benjamin — 2026-12-18 11:53 — vérification de l'ouverture du compte courant par défaut
package com.proxibanque.si.application.client;

import com.proxibanque.si.application.FakeTransactionRunner;
import com.proxibanque.si.application.port.in.CreerClientCommand;
import com.proxibanque.si.application.port.in.ModifierClientCommand;
import com.proxibanque.si.application.port.out.AgenceRepositoryPort;
import com.proxibanque.si.application.port.out.CarteRepositoryPort;
import com.proxibanque.si.application.port.out.ClientRepositoryPort;
import com.proxibanque.si.application.port.out.CompteRepositoryPort;
import com.proxibanque.si.domain.agence.Agence;
import com.proxibanque.si.domain.agence.Conseiller;
import com.proxibanque.si.domain.agence.Gerant;
import com.proxibanque.si.domain.agence.NombreMaxClientsAtteintException;
import com.proxibanque.si.domain.carte.CarteBancaire;
import com.proxibanque.si.domain.carte.StatutCarte;
import com.proxibanque.si.domain.carte.TypeCarte;
import com.proxibanque.si.domain.client.Client;
import com.proxibanque.si.domain.client.ClientNonTrouveException;
import com.proxibanque.si.domain.client.StatutClient;
import com.proxibanque.si.domain.compte.CompteCourant;
import com.proxibanque.si.domain.compte.StatutCompte;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ClientServiceTest {

    @Mock
    private AgenceRepositoryPort agenceRepository;
    @Mock
    private ClientRepositoryPort clientRepository;
    @Mock
    private CompteRepositoryPort compteRepository;
    @Mock
    private CarteRepositoryPort carteRepository;

    private ClientService service;

    @BeforeEach
    void setUp() {
        service = new ClientService(
                agenceRepository,
                clientRepository,
                compteRepository,
                carteRepository,
                new FakeTransactionRunner()
        );
    }

    @Test
    void devraitCreerClientEtLAssignerAuConseiller() {
        Conseiller conseiller = new Conseiller(UUID.randomUUID(), "Martin", "Claire");
        Agence agence = new Agence("AG001", LocalDate.now(), new Gerant(UUID.randomUUID(), "Dupont", "Jean"));
        agence.ajouterConseiller(conseiller);

        when(agenceRepository.findAgence()).thenReturn(Optional.of(agence));
        when(clientRepository.save(any(Client.class))).thenAnswer(inv -> inv.getArgument(0));
        when(agenceRepository.save(any(Agence.class))).thenAnswer(inv -> inv.getArgument(0));
        when(compteRepository.findByNumero(any())).thenReturn(Optional.empty());
        when(compteRepository.save(any(CompteCourant.class))).thenAnswer(inv -> inv.getArgument(0));

        CreerClientCommand command = new CreerClientCommand(
                conseiller.getId(), "Durand", "Alice", "10 rue Paix", "75002", "Paris", "0611223344"
        );

        Client cree = service.creerClient(command);

        assertThat(cree.getNom()).isEqualTo("Durand");
        assertThat(cree.getComptes()).hasSize(1);
        assertThat(cree.getComptes().getFirst()).isInstanceOf(CompteCourant.class);
        assertThat(conseiller.getClients()).containsExactly(cree);
        verify(clientRepository).save(cree);
        verify(agenceRepository).save(agence);
        verify(compteRepository).save(any(CompteCourant.class));
    }

    @Test
    void devraitRefuserCreationSiConseillerPlein() {
        Conseiller conseiller = new Conseiller(UUID.randomUUID(), "Martin", "Claire");
        for (int i = 1; i <= 10; i++) {
            conseiller.assignerClient(Client.creer("N" + i, "P" + i, "Rue", "75001", "Paris", "0600000000"));
        }
        Agence agence = new Agence("AG001", LocalDate.now(), new Gerant(UUID.randomUUID(), "Dupont", "Jean"));
        agence.ajouterConseiller(conseiller);

        when(agenceRepository.findAgence()).thenReturn(Optional.of(agence));

        CreerClientCommand command = new CreerClientCommand(
                conseiller.getId(), "Durand", "Alice", "10 rue Paix", "75002", "Paris", "0611223344"
        );

        assertThatThrownBy(() -> service.creerClient(command))
                .isInstanceOf(NombreMaxClientsAtteintException.class);
    }

    @Test
    void devraitModifierCoordonneesClient() {
        Client client = Client.creer("Durand", "Alice", "10 rue Paix", "75002", "Paris", "0611223344");
        when(clientRepository.findById(client.getId())).thenReturn(Optional.of(client));
        when(clientRepository.save(any(Client.class))).thenAnswer(inv -> inv.getArgument(0));

        Client modifie = service.modifierClient(client.getId(),
                new ModifierClientCommand("Durand", "Alice", "5 avenue Victor Hugo", "69002", "Lyon", "0699887766"));

        assertThat(modifie.getVille()).isEqualTo("Lyon");
        verify(clientRepository).save(client);
    }

    @Test
    void devraitCloturerLogiquementClientComptesEtCartes() {
        Client client = Client.creer("Durand", "Alice", "10 rue Paix", "75002", "Paris", "0611223344");
        CompteCourant compte = CompteCourant.ouvrir("CC-001", client.getId());
        CarteBancaire carte = CarteBancaire.emettre("4970-0001", TypeCarte.VISA_PREMIER);

        when(clientRepository.findById(client.getId())).thenReturn(Optional.of(client));
        when(compteRepository.findByClientId(client.getId())).thenReturn(List.of(compte));
        when(carteRepository.findByNumeroCompte("CC-001")).thenReturn(List.of(carte));

        service.supprimerClient(client.getId());

        assertThat(carte.getStatut()).isEqualTo(StatutCarte.DESACTIVEE);
        assertThat(compte.getStatut()).isEqualTo(StatutCompte.CLOTURE);
        assertThat(client.getStatut()).isEqualTo(StatutClient.CLOTURE);
        verify(carteRepository).saveAll(List.of(carte));
        verify(compteRepository).save(compte);
        verify(clientRepository).save(client);
    }

    @Test
    void devraitLeverExceptionSiClientIntrouvable() {
        UUID id = UUID.randomUUID();
        when(clientRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.consulterClient(id))
                .isInstanceOf(ClientNonTrouveException.class);
    }
}
