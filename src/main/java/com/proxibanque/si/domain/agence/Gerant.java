// Modification : Benjamin — 2026-12-18 11:40 — création du record Gerant
package com.proxibanque.si.domain.agence;

import java.util.Objects;
import java.util.UUID;

public record Gerant(UUID id, String nom, String prenom) {

    public Gerant {
        Objects.requireNonNull(id, "L'identifiant du gérant est obligatoire");
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom du gérant est obligatoire");
        }
        if (prenom == null || prenom.isBlank()) {
            throw new IllegalArgumentException("Le prénom du gérant est obligatoire");
        }
    }
}
