// Modification : Nathan — 2026-12-18 12:22 — création du DTO de réponse du rapport d'audit
package com.proxibanque.si.infrastructure.rest.audit;

import com.proxibanque.si.domain.audit.AnomalieAudit;
import com.proxibanque.si.domain.audit.RapportAudit;

import java.util.ArrayList;
import java.util.List;

public record RapportAuditResponse(boolean conforme, List<AnomalieResponse> anomalies) {

    public static RapportAuditResponse from(RapportAudit rapport) {
        List<AnomalieResponse> anomalies = new ArrayList<>();
        for (AnomalieAudit anomalie : rapport.getAnomalies()) {
            anomalies.add(AnomalieResponse.from(anomalie));
        }
        return new RapportAuditResponse(rapport.isConforme(), anomalies);
    }
}
