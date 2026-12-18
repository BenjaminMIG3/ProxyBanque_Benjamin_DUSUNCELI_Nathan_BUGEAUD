// Modification : Nathan — 2026-12-18 12:23 — création du DTO de réponse carte
package com.proxibanque.si.infrastructure.rest.compte;

import com.proxibanque.si.domain.carte.CarteBancaire;
import com.proxibanque.si.domain.carte.StatutCarte;
import com.proxibanque.si.domain.carte.TypeCarte;

public record CarteResponse(String numeroCarte, TypeCarte typeCarte, StatutCarte statut) {

    public static CarteResponse from(CarteBancaire carte) {
        return new CarteResponse(carte.getNumeroCarte(), carte.getTypeCarte(), carte.getStatut());
    }
}
