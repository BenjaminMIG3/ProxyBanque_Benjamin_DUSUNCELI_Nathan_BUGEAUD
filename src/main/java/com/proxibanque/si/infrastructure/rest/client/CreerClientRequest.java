// Modification : Nathan — 2026-12-18 12:22 — création du DTO de création de client
package com.proxibanque.si.infrastructure.rest.client;

import com.proxibanque.si.application.port.in.CreerClientCommand;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.util.UUID;

public record CreerClientRequest(
        @NotNull(message = "Le conseiller est obligatoire") UUID conseillerId,
        @NotBlank(message = "Le nom est obligatoire") String nom,
        @NotBlank(message = "Le prénom est obligatoire") String prenom,
        @NotBlank(message = "L'adresse est obligatoire") String adresse,
        @NotBlank(message = "Le code postal est obligatoire")
        @Pattern(regexp = "\\d{5}", message = "Le code postal doit faire 5 chiffres") String codePostal,
        @NotBlank(message = "La ville est obligatoire") String ville,
        @NotBlank(message = "Le téléphone est obligatoire") String telephone
) {

    public CreerClientCommand toCommand() {
        return new CreerClientCommand(conseillerId, nom, prenom, adresse, codePostal, ville, telephone);
    }
}
