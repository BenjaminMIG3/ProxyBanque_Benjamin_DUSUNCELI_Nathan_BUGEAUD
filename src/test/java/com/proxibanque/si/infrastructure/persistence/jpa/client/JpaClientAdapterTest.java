// Modification : Benjamin — 2026-12-18 12:04 — création des tests @DataJpaTest de JpaClientAdapter
package com.proxibanque.si.infrastructure.persistence.jpa.client;

import com.proxibanque.si.domain.client.Client;
import com.proxibanque.si.domain.client.StatutClient;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
@Import(JpaClientAdapter.class)
class JpaClientAdapterTest {

    @Autowired
    private JpaClientAdapter adapter;

    @Autowired
    private TestEntityManager entityManager;

    private Client relire(Client client) {
        entityManager.flush();
        entityManager.clear();
        return adapter.findById(client.getId()).orElseThrow();
    }

    @Test
    void devraitEnregistrerModifierEtCloturerClientEnBase() {
        Client client = Client.creer("Durand", "Alice", "10 rue Paix", "75002", "Paris", "0611223344");
        adapter.save(client);

        Client relu = relire(client);
        assertThat(relu.getNom()).isEqualTo("Durand");
        assertThat(relu.getStatut()).isEqualTo(StatutClient.ACTIF);

        relu.modifierCoordonnees("Durand", "Alice", "20 rue Neuve", "69001", "Lyon", "0699887766");
        relu.cloturer();
        adapter.save(relu);

        Client cloture = relire(relu);
        assertThat(cloture.getVille()).isEqualTo("Lyon");
        assertThat(cloture.getStatut()).isEqualTo(StatutClient.CLOTURE);
        assertThat(cloture.getDateCloture()).isNotNull();
    }

    @Test
    void devraitListerTousLesClientsYComprisClotures() {
        Client actif = Client.creer("Durand", "Alice", "10 rue Paix", "75002", "Paris", "0611223344");
        Client cloture = Client.creer("Bernard", "Luc", "5 rue Hugo", "69002", "Lyon", "0699887766");
        cloture.cloturer();

        adapter.save(actif);
        adapter.save(cloture);
        entityManager.flush();
        entityManager.clear();

        List<Client> tous = adapter.findAll();
        assertThat(tous).extracting(Client::getId)
                .containsExactlyInAnyOrder(actif.getId(), cloture.getId());
    }
}
