// Modification : Nathan — 2026-12-18 11:24 — création du service comptes / cartes (ouverture sans vérif client pour l'instant)
// Modification : Nathan — 2026-12-18 11:30 — comptes clôturés ignorés à l'ouverture, commentaires allégés
// Modification : Nathan — 2026-12-18 11:35 — estOuvert renommé estActif
// Modification : Nathan — 2026-12-18 11:50 — vérification du client (existe et actif) via ClientRepositoryPort avant l'ouverture d'un compte
package com.proxibanque.si.application.compte;

import com.proxibanque.si.application.port.in.AssocierCarteCommand;
import com.proxibanque.si.application.port.in.GererCompteUseCase;
import com.proxibanque.si.application.port.out.ClientRepositoryPort;
import com.proxibanque.si.application.port.out.CompteRepositoryPort;
import com.proxibanque.si.application.port.out.TransactionRunner;
import com.proxibanque.si.domain.carte.CarteBancaire;
import com.proxibanque.si.domain.client.Client;
import com.proxibanque.si.domain.client.ClientClotureException;
import com.proxibanque.si.domain.client.ClientNonTrouveException;
import com.proxibanque.si.domain.compte.Compte;
import com.proxibanque.si.domain.compte.CompteCourant;
import com.proxibanque.si.domain.compte.CompteDejaExistantException;
import com.proxibanque.si.domain.compte.CompteEpargne;
import com.proxibanque.si.domain.compte.CompteNonTrouveException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Random;
import java.util.UUID;

public class CompteService implements GererCompteUseCase {

    private final CompteRepositoryPort compteRepository;
    private final ClientRepositoryPort clientRepository;
    private final TransactionRunner tx;
    private final Random random = new Random();

    public CompteService(CompteRepositoryPort compteRepository, ClientRepositoryPort clientRepository,
                         TransactionRunner tx) {
        this.compteRepository = compteRepository;
        this.clientRepository = clientRepository;
        this.tx = tx;
    }

    @Override
    public CompteCourant ouvrirCompteCourant(UUID clientId) {
        return tx.execute(() -> {
            verifierClientActif(clientId);

            // un seul compte courant ouvert par client (les clôturés ne comptent pas)
            for (Compte compte : compteRepository.findByClientId(clientId)) {
                if (compte instanceof CompteCourant && compte.estActif()) {
                    throw new CompteDejaExistantException(clientId, "compte courant");
                }
            }

            CompteCourant compte = CompteCourant.ouvrir(genererNumeroCompte(), clientId);
            return (CompteCourant) compteRepository.save(compte);
        });
    }

    @Override
    public CompteEpargne ouvrirCompteEpargne(UUID clientId) {
        return tx.execute(() -> {
            verifierClientActif(clientId);

            // un seul compte épargne ouvert par client
            for (Compte compte : compteRepository.findByClientId(clientId)) {
                if (compte instanceof CompteEpargne && compte.estActif()) {
                    throw new CompteDejaExistantException(clientId, "compte épargne");
                }
            }

            CompteEpargne compte = CompteEpargne.ouvrir(genererNumeroCompte(), clientId);
            return (CompteEpargne) compteRepository.save(compte);
        });
    }

    @Override
    public List<Compte> listerComptes(UUID clientId) {
        return tx.executeReadOnly(() -> compteRepository.findByClientId(clientId));
    }

    @Override
    public void modifierDecouvert(String numeroCompte, BigDecimal decouvert) {
        tx.run(() -> {
            Compte compte = trouverCompte(numeroCompte);

            if (!(compte instanceof CompteCourant courant)) {
                throw new IllegalArgumentException("Le découvert ne concerne que les comptes courants");
            }

            courant.modifierDecouvert(decouvert);
            compteRepository.save(courant);
        });
    }

    @Override
    public CarteBancaire associerCarte(String numeroCompte, AssocierCarteCommand command) {
        return tx.execute(() -> {
            Compte compte = trouverCompte(numeroCompte);

            CarteBancaire carte = CarteBancaire.emettre(genererNumeroCarte(), command.typeCarte());
            compte.associerCarte(carte);

            // la carte est sauvegardée avec son compte
            compteRepository.save(compte);
            return carte;
        });
    }

    // on n'ouvre pas de compte pour un client inconnu ou clôturé
    private void verifierClientActif(UUID clientId) {
        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new ClientNonTrouveException(clientId));
        if (!client.estActif()) {
            throw new ClientClotureException(clientId);
        }
    }

    private Compte trouverCompte(String numeroCompte) {
        return compteRepository.findByNumero(numeroCompte)
                .orElseThrow(() -> new CompteNonTrouveException(numeroCompte));
    }

    // 11 chiffres au hasard, on recommence si le numéro existe déjà
    private String genererNumeroCompte() {
        String numero;
        do {
            numero = genererChiffres(11);
        } while (compteRepository.findByNumero(numero).isPresent());
        return numero;
    }

    private String genererNumeroCarte() {
        return genererChiffres(16);
    }

    private String genererChiffres(int nombre) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < nombre; i++) {
            sb.append(random.nextInt(10));
        }
        return sb.toString();
    }
}
