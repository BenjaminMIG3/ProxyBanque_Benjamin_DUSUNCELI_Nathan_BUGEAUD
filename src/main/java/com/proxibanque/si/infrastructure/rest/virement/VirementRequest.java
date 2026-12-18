// Modification : Nathan — 2026-12-18 12:23 — création du DTO de virement
package com.proxibanque.si.infrastructure.rest.virement;

import com.proxibanque.si.application.port.in.VirementCommand;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record VirementRequest(
        @NotBlank(message = "Le compte source est obligatoire") String numeroCompteSource,
        @NotBlank(message = "Le compte destination est obligatoire") String numeroCompteDestination,
        @NotNull(message = "Le montant est obligatoire")
        @Positive(message = "Le montant doit être positif") BigDecimal montant
) {

    public VirementCommand toCommand() {
        return new VirementCommand(numeroCompteSource, numeroCompteDestination, montant);
    }
}
