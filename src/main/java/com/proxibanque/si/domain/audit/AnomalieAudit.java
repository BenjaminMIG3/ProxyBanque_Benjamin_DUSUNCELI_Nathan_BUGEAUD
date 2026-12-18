// Modification : Benjamin — 2026-12-18 11:40 — création du record AnomalieAudit
package com.proxibanque.si.domain.audit;

import java.math.BigDecimal;
import java.util.Objects;

public record AnomalieAudit(String numeroCompte, BigDecimal solde, BigDecimal seuil) {

    public AnomalieAudit {
        if (numeroCompte == null || numeroCompte.isBlank()) {
            throw new IllegalArgumentException("Le numéro de compte est obligatoire");
        }
        Objects.requireNonNull(solde, "Le solde est obligatoire");
        Objects.requireNonNull(seuil, "Le seuil est obligatoire");
    }
}
