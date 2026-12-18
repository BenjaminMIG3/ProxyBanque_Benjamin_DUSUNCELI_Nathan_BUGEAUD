// Modification : Nathan — 2026-12-18 11:25 — création des tests du service de crédit
package com.proxibanque.si.application.credit;

import com.proxibanque.si.application.port.in.SimulationCreditCommand;
import com.proxibanque.si.domain.credit.SimulationCredit;
import com.proxibanque.si.domain.credit.TypeCredit;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class CreditServiceTest {

    @Test
    void simulerCreditUtiliseLeTauxDuType() {
        CreditService service = new CreditService();

        SimulationCredit simulation = service.simulerCredit(
                new SimulationCreditCommand(TypeCredit.CONSOMMATION, new BigDecimal("10000"), 12));

        assertThat(simulation.tauxAnnuelFixe()).isEqualByComparingTo("0.19");
        assertThat(simulation.mensualite()).isEqualByComparingTo("921.57");
    }
}
