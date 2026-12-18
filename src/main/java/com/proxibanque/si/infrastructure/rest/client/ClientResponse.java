// Modification : Nathan — 2026-12-18 12:22 — création du DTO de réponse client
package com.proxibanque.si.infrastructure.rest.client;

import com.proxibanque.si.domain.client.Client;
import com.proxibanque.si.domain.client.StatutClient;

import java.time.LocalDateTime;
import java.util.UUID;

public record ClientResponse(UUID id, String nom, String prenom, String adresse, String codePostal,
                             String ville, String telephone, StatutClient statut, LocalDateTime dateCloture) {

    public static ClientResponse from(Client client) {
        return new ClientResponse(client.getId(), client.getNom(), client.getPrenom(), client.getAdresse(),
                client.getCodePostal(), client.getVille(), client.getTelephone(), client.getStatut(),
                client.getDateCloture());
    }
}
