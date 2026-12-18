// Modification : Nathan — 2026-12-18 12:23 — création du DTO de simulation de crédit
package com.proxibanque.si.infrastructure.rest.credit;

import com.proxibanque.si.application.port.in.SimulationCreditCommand;
import com.proxibanque.si.domain.credit.TypeCredit;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record SimulationCreditRequest(
        @NotNull(message = "Le type de crédit est obligatoire") TypeCredit typeCredit,
        @NotNull(message = "Le montant est obligatoire")
        @Positive(message = "Le montant doit être positif") BigDecimal montant,
        @NotNull(message = "La durée est obligatoire")
        @Positive(message = "La durée doit être positive") Integer dureeMois
) {

    public SimulationCreditCommand toCommand() {
        return new SimulationCreditCommand(typeCredit, montant, dureeMois);
    }
}
