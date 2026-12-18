// Modification : Nathan — 2026-12-18 12:22 — création du DTO de réponse d'une anomalie d'audit
package com.proxibanque.si.infrastructure.rest.audit;

import com.proxibanque.si.domain.audit.AnomalieAudit;

import java.math.BigDecimal;

public record AnomalieResponse(String numeroCompte, BigDecimal solde, BigDecimal seuil) {

    public static AnomalieResponse from(AnomalieAudit anomalie) {
        return new AnomalieResponse(anomalie.numeroCompte(), anomalie.solde(), anomalie.seuil());
    }
}
