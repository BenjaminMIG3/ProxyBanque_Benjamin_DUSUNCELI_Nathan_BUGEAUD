// Modification : Nathan — 2026-12-18 11:58 — création de l'entité JPA du compte épargne
package com.proxibanque.si.infrastructure.persistence.jpa.compte;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.math.BigDecimal;

@Entity
@DiscriminatorValue("EPARGNE")
public class CompteEpargneEntity extends CompteEntity {

    @Column(name = "taux_remuneration", precision = 5, scale = 4)
    private BigDecimal tauxRemuneration;

    public CompteEpargneEntity() {
    }

    public BigDecimal getTauxRemuneration() {
        return tauxRemuneration;
    }

    public void setTauxRemuneration(BigDecimal tauxRemuneration) {
        this.tauxRemuneration = tauxRemuneration;
    }
}
