// Modification : Benjamin — 2026-12-18 11:40 — création du modèle RapportAudit
package com.proxibanque.si.domain.audit;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class RapportAudit {

    public static final BigDecimal SEUIL_PARTICULIER = new BigDecimal("5000");
    public static final BigDecimal SEUIL_ENTREPRISE = new BigDecimal("50000");

    private final List<AnomalieAudit> anomalies = new ArrayList<>();

    public void ajouterAnomalie(AnomalieAudit anomalie) {
        anomalies.add(Objects.requireNonNull(anomalie, "L'anomalie est obligatoire"));
    }

    public boolean isConforme() {
        return anomalies.isEmpty();
    }

    public List<AnomalieAudit> getAnomalies() {
        return List.copyOf(anomalies);
    }
}
