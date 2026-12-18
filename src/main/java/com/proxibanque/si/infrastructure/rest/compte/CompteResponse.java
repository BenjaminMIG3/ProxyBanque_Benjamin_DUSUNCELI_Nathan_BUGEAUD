// Modification : Nathan — 2026-12-18 12:23 — création du DTO de réponse compte
package com.proxibanque.si.infrastructure.rest.compte;

import com.proxibanque.si.domain.carte.CarteBancaire;
import com.proxibanque.si.domain.compte.Compte;
import com.proxibanque.si.domain.compte.CompteCourant;
import com.proxibanque.si.domain.compte.CompteEpargne;
import com.proxibanque.si.domain.compte.StatutCompte;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

// autorisationDecouvert rempli pour un courant, tauxRemuneration pour un épargne, null sinon
public record CompteResponse(String numeroCompte, String type, UUID clientId, BigDecimal solde,
                             LocalDate dateOuverture, StatutCompte statut, LocalDateTime dateCloture,
                             BigDecimal autorisationDecouvert, BigDecimal tauxRemuneration,
                             List<CarteResponse> cartes) {

    public static CompteResponse from(Compte compte) {
        String type = null;
        BigDecimal decouvert = null;
        BigDecimal taux = null;
        if (compte instanceof CompteCourant courant) {
            type = "COURANT";
            decouvert = courant.getAutorisationDecouvert();
        } else if (compte instanceof CompteEpargne epargne) {
            type = "EPARGNE";
            taux = epargne.getTauxRemuneration();
        }

        List<CarteResponse> cartes = new ArrayList<>();
        for (CarteBancaire carte : compte.getCartes()) {
            cartes.add(CarteResponse.from(carte));
        }

        return new CompteResponse(compte.getNumeroCompte(), type, compte.getClientId(), compte.getSolde(),
                compte.getDateOuverture(), compte.getStatut(), compte.getDateCloture(), decouvert, taux, cartes);
    }
}
