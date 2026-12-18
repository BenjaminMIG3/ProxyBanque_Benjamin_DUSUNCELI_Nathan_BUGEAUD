// Modification : Nathan — 2026-12-18 11:25 — création des tests de la simulation de crédit
package com.proxibanque.si.domain.credit;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SimulationCreditTest {

    @Test
    void creditConsommation10000Sur12Mois() {
        SimulationCredit simulation = SimulationCredit.calculer(TypeCredit.CONSOMMATION, new BigDecimal("10000"), 12);

        // valeurs calculées à la main avec la formule (coût = 921.57 * 12 - 10000)
        assertThat(simulation.mensualite()).isEqualByComparingTo("921.57");
        assertThat(simulation.coutTotal()).isEqualByComparingTo("1058.84");
        assertThat(simulation.tauxAnnuelFixe()).isEqualByComparingTo("0.19");
    }

    @Test
    void creditImmobilier200000Sur20Ans() {
        SimulationCredit simulation = SimulationCredit.calculer(TypeCredit.IMMOBILIER, new BigDecimal("200000"), 240);

        assertThat(simulation.mensualite()).isEqualByComparingTo("1211.96");
    }

    @Test
    void parametresInvalidesRefuses() {
        assertThatThrownBy(() -> SimulationCredit.calculer(TypeCredit.IMMOBILIER, BigDecimal.ZERO, 12))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> SimulationCredit.calculer(TypeCredit.IMMOBILIER, new BigDecimal("1000"), 0))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> SimulationCredit.calculer(null, new BigDecimal("1000"), 12))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
