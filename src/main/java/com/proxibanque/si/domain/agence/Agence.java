// Modification : Benjamin — 2026-12-18 11:40 — création de l'agrégat Agence
package com.proxibanque.si.domain.agence;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.regex.Pattern;

public class Agence {

    private static final Pattern ID_PATTERN = Pattern.compile("^[a-zA-Z0-9]{5}$");

    private final String id;
    private final LocalDate dateCreation;
    private final Gerant gerant;
    private final List<Conseiller> conseillers = new ArrayList<>();

    public Agence(String id, LocalDate dateCreation, Gerant gerant) {
        if (id == null || !ID_PATTERN.matcher(id).matches()) {
            throw new IllegalArgumentException("L'identifiant de l'agence doit contenir exactement 5 caractères alphanumériques");
        }
        this.id = id;
        this.dateCreation = Objects.requireNonNull(dateCreation, "La date de création est obligatoire");
        this.gerant = Objects.requireNonNull(gerant, "Le gérant est obligatoire");
    }

    public void ajouterConseiller(Conseiller conseiller) {
        Objects.requireNonNull(conseiller, "Le conseiller est obligatoire");
        if (!conseillers.contains(conseiller)) {
            conseillers.add(conseiller);
        }
    }

    public Optional<Conseiller> trouverConseiller(UUID conseillerId) {
        Objects.requireNonNull(conseillerId, "L'identifiant du conseiller est obligatoire");
        return conseillers.stream()
                .filter(c -> c.getId().equals(conseillerId))
                .findFirst();
    }

    public String getId() {
        return id;
    }

    public LocalDate getDateCreation() {
        return dateCreation;
    }

    public Gerant getGerant() {
        return gerant;
    }

    public List<Conseiller> getConseillers() {
        return List.copyOf(conseillers);
    }
}
