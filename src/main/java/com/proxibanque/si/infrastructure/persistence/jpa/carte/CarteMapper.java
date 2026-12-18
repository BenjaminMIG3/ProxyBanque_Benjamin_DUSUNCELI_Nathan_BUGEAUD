// Modification : Nathan — 2026-12-18 11:58 — création du mapper carte entité <-> domaine
package com.proxibanque.si.infrastructure.persistence.jpa.carte;

import com.proxibanque.si.domain.carte.CarteBancaire;
import com.proxibanque.si.infrastructure.persistence.jpa.compte.CompteEntity;

public final class CarteMapper {

    private CarteMapper() {
    }

    public static CarteBancaire toDomain(CarteBancaireEntity entity) {
        return CarteBancaire.restore(entity.getNumeroCarte(), entity.getTypeCarte(), entity.getStatut());
    }

    public static CarteBancaireEntity toEntity(CarteBancaire carte, CompteEntity compte) {
        return new CarteBancaireEntity(carte.getNumeroCarte(), carte.getTypeCarte(), carte.getStatut(), compte);
    }
}
