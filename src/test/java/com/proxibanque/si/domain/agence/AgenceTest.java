// Modification : Benjamin — 2026-12-18 11:40 — création des tests unitaires de Agence
package com.proxibanque.si.domain.agence;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AgenceTest {

    private final Gerant gerant = new Gerant(UUID.randomUUID(), "Dupont", "Jean");

    @Test
    void devraitCreerAgenceAvecIdValideEtAjouterConseiller() {
        Agence agence = new Agence("AG001", LocalDate.of(2026, 1, 1), gerant);
        Conseiller conseiller = new Conseiller(UUID.randomUUID(), "Martin", "Claire");

        agence.ajouterConseiller(conseiller);

        assertThat(agence.getId()).isEqualTo("AG001");
        assertThat(agence.getGerant()).isEqualTo(gerant);
        assertThat(agence.getConseillers()).containsExactly(conseiller);
        assertThat(agence.trouverConseiller(conseiller.getId())).contains(conseiller);
    }

    @Test
    void devraitRefuserIdAgenceInvalide() {
        assertThatThrownBy(() -> new Agence("AG01", LocalDate.now(), gerant))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Agence("AG-01", LocalDate.now(), gerant))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void devraitRetournerVueNonModifiableDesConseillers() {
        Agence agence = new Agence("AG001", LocalDate.now(), gerant);
        Conseiller conseiller = new Conseiller(UUID.randomUUID(), "Martin", "Claire");

        assertThatThrownBy(() -> agence.getConseillers().add(conseiller))
                .isInstanceOf(UnsupportedOperationException.class);
    }
}
