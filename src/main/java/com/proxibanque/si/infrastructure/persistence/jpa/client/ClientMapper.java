// Modification : Benjamin — 2026-12-18 12:04 — création du mapper ClientMapper
package com.proxibanque.si.infrastructure.persistence.jpa.client;

import com.proxibanque.si.domain.client.Client;

public final class ClientMapper {

    private ClientMapper() {
    }

    public static ClientEntity toNouvelleEntity(Client client) {
        ClientEntity entity = new ClientEntity();
        entity.setId(client.getId());
        mettreAJour(entity, client);
        return entity;
    }

    public static void mettreAJour(ClientEntity entity, Client client) {
        entity.setNom(client.getNom());
        entity.setPrenom(client.getPrenom());
        entity.setAdresse(client.getAdresse());
        entity.setCodePostal(client.getCodePostal());
        entity.setVille(client.getVille());
        entity.setTelephone(client.getTelephone());
        entity.setStatut(client.getStatut());
        entity.setDateCloture(client.getDateCloture());
    }

    public static Client toDomain(ClientEntity entity) {
        return new Client(
                entity.getId(),
                entity.getNom(),
                entity.getPrenom(),
                entity.getAdresse(),
                entity.getCodePostal(),
                entity.getVille(),
                entity.getTelephone(),
                entity.getStatut(),
                entity.getDateCloture()
        );
    }
}
