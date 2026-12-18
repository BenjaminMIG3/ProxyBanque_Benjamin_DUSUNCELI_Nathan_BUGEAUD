// Modification : Nathan — 2026-12-18 11:58 — création de l'entité JPA du compte courant
package com.proxibanque.si.infrastructure.persistence.jpa.compte;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.math.BigDecimal;

@Entity
@DiscriminatorValue("COURANT")
public class CompteCourantEntity extends CompteEntity {

    // nullable côté base car la colonne est partagée avec les comptes épargne
    @Column(name = "autorisation_decouvert", precision = 19, scale = 2)
    private BigDecimal autorisationDecouvert;

    public CompteCourantEntity() {
    }

    public BigDecimal getAutorisationDecouvert() {
        return autorisationDecouvert;
    }

    public void setAutorisationDecouvert(BigDecimal autorisationDecouvert) {
        this.autorisationDecouvert = autorisationDecouvert;
    }
}
