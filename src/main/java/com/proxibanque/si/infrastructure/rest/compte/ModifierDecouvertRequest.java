// Modification : Nathan — 2026-12-18 12:23 — création du DTO de modification du découvert
package com.proxibanque.si.infrastructure.rest.compte;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

public record ModifierDecouvertRequest(
        @NotNull(message = "Le découvert est obligatoire")
        @PositiveOrZero(message = "Le découvert ne peut pas être négatif") BigDecimal decouvert
) {
}
