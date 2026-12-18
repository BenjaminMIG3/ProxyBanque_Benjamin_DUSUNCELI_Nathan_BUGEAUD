// Modification : Nathan — 2026-12-18 11:23 — création de la carte bancaire (emettre, desactiver)
// Modification : Nathan — 2026-12-18 11:30 — requireNonNull, commentaires allégés (AGENTS.md)
package com.proxibanque.si.domain.carte;

import java.util.Objects;

// Toujours rattachée à un compte : c'est le Compte qui contient ses cartes
public class CarteBancaire {

    private final String numeroCarte;
    private final TypeCarte typeCarte;
    private StatutCarte statut;

    private CarteBancaire(String numeroCarte, TypeCarte typeCarte, StatutCarte statut) {
        this.numeroCarte = Objects.requireNonNull(numeroCarte);
        this.typeCarte = typeCarte;
        this.statut = statut;
    }

    public static CarteBancaire emettre(String numeroCarte, TypeCarte typeCarte) {
        if (typeCarte == null) {
            throw new IllegalArgumentException("Le type de carte est obligatoire");
        }
        return new CarteBancaire(numeroCarte, typeCarte, StatutCarte.ACTIVE);
    }

    // utilisé par l'adaptateur JPA pour recréer une carte existante
    public static CarteBancaire restore(String numeroCarte, TypeCarte typeCarte, StatutCarte statut) {
        return new CarteBancaire(numeroCarte, typeCarte, statut);
    }

    public void desactiver() {
        statut = StatutCarte.DESACTIVEE;
    }

    public boolean estActive() {
        return statut == StatutCarte.ACTIVE;
    }

    public String getNumeroCarte() {
        return numeroCarte;
    }

    public TypeCarte getTypeCarte() {
        return typeCarte;
    }

    public StatutCarte getStatut() {
        return statut;
    }
}
