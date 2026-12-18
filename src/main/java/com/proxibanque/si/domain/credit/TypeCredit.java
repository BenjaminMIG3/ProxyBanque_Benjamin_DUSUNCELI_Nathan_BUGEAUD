// Modification : Nathan — 2026-12-18 11:23 — création de l'enum (conso 19 %, immo 4 %)
// Modification : Nathan — 2026-12-18 11:30 — commentaires évidents retirés (AGENTS.md)
package com.proxibanque.si.domain.credit;

import java.math.BigDecimal;

public enum TypeCredit {
    CONSOMMATION(new BigDecimal("0.19")),
    IMMOBILIER(new BigDecimal("0.04"));

    private BigDecimal tauxAnnuelFixe;

    TypeCredit(BigDecimal tauxAnnuelFixe) {
        this.tauxAnnuelFixe = tauxAnnuelFixe;
    }

    public BigDecimal getTauxAnnuelFixe() {
        return tauxAnnuelFixe;
    }
}
