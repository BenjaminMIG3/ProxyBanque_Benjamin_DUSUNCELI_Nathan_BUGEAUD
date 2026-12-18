// Modification : Benjamin — 2026-12-18 12:04 — création des tests @DataJpaTest de JpaAgenceAdapter
package com.proxibanque.si.infrastructure.persistence.jpa.agence;

import com.proxibanque.si.domain.agence.Agence;
import com.proxibanque.si.domain.agence.Conseiller;
import com.proxibanque.si.domain.agence.Gerant;
import com.proxibanque.si.domain.client.Client;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
@Import(JpaAgenceAdapter.class)
class JpaAgenceAdapterTest {

    @Autowired
    private JpaAgenceAdapter adapter;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void devraitEnregistrerEtRelireAgenceAvecGerantConseillersEtClients() {
        Gerant gerant = new Gerant(UUID.randomUUID(), "Dupont", "Jean");
        Agence agence = new Agence("AG001", LocalDate.of(2026, 1, 15), gerant);
        Conseiller conseiller = new Conseiller(UUID.randomUUID(), "Martin", "Claire");
        Client client = Client.creer("Durand", "Alice", "10 rue Paix", "75002", "Paris", "0611223344");
        conseiller.assignerClient(client);
        agence.ajouterConseiller(conseiller);

        adapter.save(agence);
        entityManager.flush();
        entityManager.clear();

        Agence relue = adapter.findAgence().orElseThrow();
        assertThat(relue.getId()).isEqualTo("AG001");
        assertThat(relue.getGerant()).isEqualTo(gerant);
        assertThat(relue.getConseillers()).hasSize(1);
        assertThat(relue.getConseillers().getFirst().getClients()).hasSize(1);
        assertThat(relue.getConseillers().getFirst().getClients().getFirst().getId()).isEqualTo(client.getId());
    }

    @Test
    void devraitMettreAJourAgenceExistanteAvecNouveauClient() {
        Gerant gerant = new Gerant(UUID.randomUUID(), "Dupont", "Jean");
        Agence agence = new Agence("AG001", LocalDate.of(2026, 1, 15), gerant);
        Conseiller conseiller = new Conseiller(UUID.randomUUID(), "Martin", "Claire");
        agence.ajouterConseiller(conseiller);
        adapter.save(agence);
        entityManager.flush();
        entityManager.clear();

        Agence chargee = adapter.findAgence().orElseThrow();
        Client nouveau = Client.creer("Bernard", "Luc", "5 rue Victor Hugo", "69002", "Lyon", "0699887766");
        chargee.trouverConseiller(conseiller.getId()).orElseThrow().assignerClient(nouveau);
        adapter.save(chargee);
        entityManager.flush();
        entityManager.clear();

        Agence relue = adapter.findAgence().orElseThrow();
        assertThat(relue.trouverConseiller(conseiller.getId()).orElseThrow().getClients())
                .extracting(Client::getNom)
                .containsExactly("Bernard");
    }
}
