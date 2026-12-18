// Modification : Nathan — 2026-12-18 11:19 — création du port d'entrée comptes / cartes
package com.proxibanque.si.application.port.in;

import com.proxibanque.si.domain.carte.CarteBancaire;
import com.proxibanque.si.domain.compte.Compte;
import com.proxibanque.si.domain.compte.CompteCourant;
import com.proxibanque.si.domain.compte.CompteEpargne;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public interface GererCompteUseCase {

    CompteCourant ouvrirCompteCourant(UUID clientId);

    CompteEpargne ouvrirCompteEpargne(UUID clientId);

    List<Compte> listerComptes(UUID clientId);

    void modifierDecouvert(String numeroCompte, BigDecimal decouvert);

    CarteBancaire associerCarte(String numeroCompte, AssocierCarteCommand command);
}
