// Modification : Benjamin — 2026-12-18 11:40 — création des tests unitaires de RapportAudit
package com.proxibanque.si.domain.audit;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RapportAuditTest {

    @Test
    void devraitEtreConformeSansAnomalie() {
        RapportAudit rapport = new RapportAudit();

        assertThat(rapport.isConforme()).isTrue();
        assertThat(rapport.getAnomalies()).isEmpty();
    }

    @Test
    void devraitDevenirNonConformeAvecAnomalie() {
        RapportAudit rapport = new RapportAudit();
        AnomalieAudit anomalie = new AnomalieAudit("CC-001", new BigDecimal("-6000"), RapportAudit.SEUIL_PARTICULIER);

        rapport.ajouterAnomalie(anomalie);

        assertThat(rapport.isConforme()).isFalse();
        assertThat(rapport.getAnomalies()).containsExactly(anomalie);
        assertThatThrownBy(() -> rapport.getAnomalies().add(anomalie))
                .isInstanceOf(UnsupportedOperationException.class);
    }
}
