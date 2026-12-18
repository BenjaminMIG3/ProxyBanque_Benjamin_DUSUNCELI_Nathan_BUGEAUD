// Modification : Nathan — 2026-12-18 12:22 — création du DTO de modification de client
package com.proxibanque.si.infrastructure.rest.client;

import com.proxibanque.si.application.port.in.ModifierClientCommand;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record ModifierClientRequest(
        @NotBlank(message = "Le nom est obligatoire") String nom,
        @NotBlank(message = "Le prénom est obligatoire") String prenom,
        @NotBlank(message = "L'adresse est obligatoire") String adresse,
        @NotBlank(message = "Le code postal est obligatoire")
        @Pattern(regexp = "\\d{5}", message = "Le code postal doit faire 5 chiffres") String codePostal,
        @NotBlank(message = "La ville est obligatoire") String ville,
        @NotBlank(message = "Le téléphone est obligatoire") String telephone
) {

    public ModifierClientCommand toCommand() {
        return new ModifierClientCommand(nom, prenom, adresse, codePostal, ville, telephone);
    }
}
