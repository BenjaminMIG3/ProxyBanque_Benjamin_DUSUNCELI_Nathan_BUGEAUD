// Modification : Benjamin — 2026-12-18 11:40 — création de l'entité Conseiller (max 10 clients actifs)
package com.proxibanque.si.domain.agence;

import com.proxibanque.si.domain.client.Client;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class Conseiller {

    public static final int MAX_CLIENTS = 10;

    private final UUID id;
    private final String nom;
    private final String prenom;
    private final List<Client> clients = new ArrayList<>();

    public Conseiller(UUID id, String nom, String prenom) {
        this.id = Objects.requireNonNull(id, "L'identifiant du conseiller est obligatoire");
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom du conseiller est obligatoire");
        }
        if (prenom == null || prenom.isBlank()) {
            throw new IllegalArgumentException("Le prénom du conseiller est obligatoire");
        }
        this.nom = nom;
        this.prenom = prenom;
    }

    public boolean peutAjouterClient() {
        long clientsActifs = clients.stream()
                .filter(Client::estActif)
                .count();
        return clientsActifs < MAX_CLIENTS;
    }

    public void assignerClient(Client client) {
        Objects.requireNonNull(client, "Le client est obligatoire");
        if (!peutAjouterClient()) {
            throw new NombreMaxClientsAtteintException(id, MAX_CLIENTS);
        }
        if (!clients.contains(client)) {
            clients.add(client);
        }
    }

    public UUID getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public List<Client> getClients() {
        return List.copyOf(clients);
    }
}
