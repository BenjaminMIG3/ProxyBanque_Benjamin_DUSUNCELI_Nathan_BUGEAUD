// Modification : Benjamin — 2026-12-18 11:40 — création des tests unitaires de Conseiller
package com.proxibanque.si.domain.agence;

import com.proxibanque.si.domain.client.Client;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ConseillerTest {

    private Client nouveauClient(int index) {
        return Client.creer("Nom" + index, "Prenom" + index, "1 rue Test", "75001", "Paris", "0600000000");
    }

    @Test
    void devraitAssignerJusquaDixClients() {
        Conseiller conseiller = new Conseiller(UUID.randomUUID(), "Martin", "Claire");

        for (int i = 1; i <= 10; i++) {
            assertThat(conseiller.peutAjouterClient()).isTrue();
            conseiller.assignerClient(nouveauClient(i));
        }

        assertThat(conseiller.peutAjouterClient()).isFalse();
        assertThat(conseiller.getClients()).hasSize(10);
    }

    @Test
    void devraitRefuserOnziemeClientActif() {
        Conseiller conseiller = new Conseiller(UUID.randomUUID(), "Martin", "Claire");
        for (int i = 1; i <= 10; i++) {
            conseiller.assignerClient(nouveauClient(i));
        }

        assertThatThrownBy(() -> conseiller.assignerClient(nouveauClient(11)))
                .isInstanceOf(NombreMaxClientsAtteintException.class);
    }

    @Test
    void devraitLibererCapaciteQuandUnClientEstCloture() {
        Conseiller conseiller = new Conseiller(UUID.randomUUID(), "Martin", "Claire");
        Client premier = nouveauClient(1);
        conseiller.assignerClient(premier);
        for (int i = 2; i <= 10; i++) {
            conseiller.assignerClient(nouveauClient(i));
        }

        premier.cloturer();

        assertThat(conseiller.peutAjouterClient()).isTrue();
        conseiller.assignerClient(nouveauClient(11));
        assertThat(conseiller.getClients()).hasSize(11);
    }
}
