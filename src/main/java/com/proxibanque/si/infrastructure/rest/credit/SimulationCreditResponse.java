// Modification : Nathan — 2026-12-18 12:23 — création du DTO de réponse de simulation de crédit
package com.proxibanque.si.infrastructure.rest.credit;

import com.proxibanque.si.domain.credit.SimulationCredit;
import com.proxibanque.si.domain.credit.TypeCredit;

import java.math.BigDecimal;

public record SimulationCreditResponse(TypeCredit typeCredit, BigDecimal montant, int dureeMois,
                                       BigDecimal tauxAnnuelFixe, BigDecimal mensualite, BigDecimal coutTotal) {

    public static SimulationCreditResponse from(SimulationCredit simulation) {
        return new SimulationCreditResponse(simulation.typeCredit(), simulation.montant(), simulation.dureeMois(),
                simulation.tauxAnnuelFixe(), simulation.mensualite(), simulation.coutTotal());
    }
}
