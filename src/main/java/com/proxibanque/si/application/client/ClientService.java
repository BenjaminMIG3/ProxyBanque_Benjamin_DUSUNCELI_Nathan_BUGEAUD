// Modification : Benjamin — 2026-12-18 11:40 — création du service applicatif ClientService (avec clôture logique)
// Modification : Benjamin — 2026-12-18 11:53 — ouverture automatique d'un compte courant par défaut à la création du client
package com.proxibanque.si.application.client;

import com.proxibanque.si.application.port.in.CreerClientCommand;
import com.proxibanque.si.application.port.in.GererClientUseCase;
import com.proxibanque.si.application.port.in.ModifierClientCommand;
import com.proxibanque.si.application.port.out.AgenceRepositoryPort;
import com.proxibanque.si.application.port.out.CarteRepositoryPort;
import com.proxibanque.si.application.port.out.ClientRepositoryPort;
import com.proxibanque.si.application.port.out.CompteRepositoryPort;
import com.proxibanque.si.application.port.out.TransactionRunner;
import com.proxibanque.si.domain.agence.Agence;
import com.proxibanque.si.domain.agence.AgenceNonTrouveeException;
import com.proxibanque.si.domain.agence.Conseiller;
import com.proxibanque.si.domain.carte.CarteBancaire;
import com.proxibanque.si.domain.carte.StatutCarte;
import com.proxibanque.si.domain.client.Client;
import com.proxibanque.si.domain.client.ClientNonTrouveException;
import com.proxibanque.si.domain.compte.Compte;
import com.proxibanque.si.domain.compte.CompteCourant;

import java.util.List;
import java.util.Random;
import java.util.UUID;

public class ClientService implements GererClientUseCase {

    private final AgenceRepositoryPort agenceRepository;
    private final ClientRepositoryPort clientRepository;
    private final CompteRepositoryPort compteRepository;
    private final CarteRepositoryPort carteRepository;
    private final TransactionRunner tx;
    private final Random random = new Random();

    public ClientService(AgenceRepositoryPort agenceRepository,
                         ClientRepositoryPort clientRepository,
                         CompteRepositoryPort compteRepository,
                         CarteRepositoryPort carteRepository,
                         TransactionRunner tx) {
        this.agenceRepository = agenceRepository;
        this.clientRepository = clientRepository;
        this.compteRepository = compteRepository;
        this.carteRepository = carteRepository;
        this.tx = tx;
    }

    @Override
    public Client creerClient(CreerClientCommand command) {
        return tx.execute(() -> {
            Agence agence = agenceRepository.findAgence()
                    .orElseThrow(() -> new AgenceNonTrouveeException("Aucune agence configurée"));
            Conseiller conseiller = agence.trouverConseiller(command.conseillerId())
                    .orElseThrow(() -> new IllegalArgumentException("Conseiller introuvable : " + command.conseillerId()));

            Client client = Client.creer(
                    command.nom(),
                    command.prenom(),
                    command.adresse(),
                    command.codePostal(),
                    command.ville(),
                    command.telephone()
            );
            conseiller.assignerClient(client);

            Client sauvegarde = clientRepository.save(client);
            agenceRepository.save(agence);

            CompteCourant compteCourant = CompteCourant.ouvrir(genererNumeroCompte(), sauvegarde.getId());
            compteRepository.save(compteCourant);
            sauvegarde.ajouterCompte(compteCourant);

            return sauvegarde;
        });
    }

    @Override
    public Client consulterClient(UUID clientId) {
        return tx.executeReadOnly(() -> trouverClient(clientId));
    }

    @Override
    public Client modifierClient(UUID clientId, ModifierClientCommand command) {
        return tx.execute(() -> {
            Client client = trouverClient(clientId);
            client.modifierCoordonnees(
                    command.nom(),
                    command.prenom(),
                    command.adresse(),
                    command.codePostal(),
                    command.ville(),
                    command.telephone()
            );
            return clientRepository.save(client);
        });
    }

    @Override
    public void supprimerClient(UUID clientId) {
        tx.run(() -> {
            Client client = trouverClient(clientId);

            for (Compte compte : compteRepository.findByClientId(clientId)) {
                if (compte.estActif()) {
                    List<CarteBancaire> cartes = carteRepository.findByNumeroCompte(compte.getNumeroCompte());
                    for (CarteBancaire carte : cartes) {
                        if (carte.getStatut() == StatutCarte.ACTIVE) {
                            carte.desactiver();
                        }
                    }
                    if (!cartes.isEmpty()) {
                        carteRepository.saveAll(cartes);
                    }
                    compte.cloturer();
                    compteRepository.save(compte);
                }
            }

            client.cloturer();
            clientRepository.save(client);
        });
    }

    private Client trouverClient(UUID clientId) {
        return clientRepository.findById(clientId)
                .orElseThrow(() -> new ClientNonTrouveException(clientId));
    }

    private String genererNumeroCompte() {
        String numero;
        do {
            StringBuilder sb = new StringBuilder(11);
            for (int i = 0; i < 11; i++) {
                sb.append(random.nextInt(10));
            }
            numero = sb.toString();
        } while (compteRepository.findByNumero(numero).isPresent());
        return numero;
    }
}
