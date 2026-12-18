// Modification : Nathan — 2026-12-18 12:23 — création du DTO d'association de carte
package com.proxibanque.si.infrastructure.rest.compte;

import com.proxibanque.si.application.port.in.AssocierCarteCommand;
import com.proxibanque.si.domain.carte.TypeCarte;
import jakarta.validation.constraints.NotNull;

public record AssocierCarteRequest(@NotNull(message = "Le type de carte est obligatoire") TypeCarte typeCarte) {

    public AssocierCarteCommand toCommand() {
        return new AssocierCarteCommand(typeCarte);
    }
}
