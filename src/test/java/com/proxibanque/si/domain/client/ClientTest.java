// Modification : Benjamin — 2026-12-18 11:40 — création des tests unitaires de Client
package com.proxibanque.si.domain.client;

import com.proxibanque.si.domain.compte.CompteCourant;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ClientTest {

    @Test
    void devraitCreerModifierEtAjouterCompte() {
        Client client = Client.creer("Durand", "Alice", "10 rue Paix", "75002", "Paris", "0611223344");
        CompteCourant compte = CompteCourant.ouvrir("CC-001", client.getId());

        client.modifierCoordonnees("Durand", "Alice", "20 rue Neuve", "69001", "Lyon", "0699887766");
        client.ajouterCompte(compte);

        assertThat(client.estActif()).isTrue();
        assertThat(client.getVille()).isEqualTo("Lyon");
        assertThat(client.getComptes()).containsExactly(compte);
    }

    @Test
    void devraitCloturerLogiquementEtInterdireModificationEnsuite() {
        Client client = Client.creer("Durand", "Alice", "10 rue Paix", "75002", "Paris", "0611223344");

        client.cloturer();

        assertThat(client.estActif()).isFalse();
        assertThat(client.getStatut()).isEqualTo(StatutClient.CLOTURE);
        assertThat(client.getDateCloture()).isNotNull();
        assertThatThrownBy(() -> client.modifierCoordonnees("Durand", "Alice", "20 rue Neuve", "69001", "Lyon", "0699887766"))
                .isInstanceOf(ClientClotureException.class);
        assertThatThrownBy(client::cloturer)
                .isInstanceOf(ClientClotureException.class);
    }
}
