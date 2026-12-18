// Modification : Nathan — 2026-12-18 11:19 — création de la commande de simulation
package com.proxibanque.si.application.port.in;

import com.proxibanque.si.domain.credit.TypeCredit;

import java.math.BigDecimal;

public record SimulationCreditCommand(
        TypeCredit typeCredit,
        BigDecimal montant,
        int dureeMois
) {
}
