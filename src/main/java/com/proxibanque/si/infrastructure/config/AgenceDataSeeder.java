// Modification : Benjamin — 2026-12-18 12:07 — création du seeder AgenceDataSeeder (profil dev)
package com.proxibanque.si.infrastructure.config;

import com.proxibanque.si.application.port.out.AgenceRepositoryPort;
import com.proxibanque.si.domain.agence.Agence;
import com.proxibanque.si.domain.agence.Conseiller;
import com.proxibanque.si.domain.agence.Gerant;
import com.proxibanque.si.domain.client.Client;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.UUID;

@Component
@Profile("dev")
@Order(1)
public class AgenceDataSeeder implements ApplicationRunner {

    private final AgenceRepositoryPort agenceRepository;

    public AgenceDataSeeder(AgenceRepositoryPort agenceRepository) {
        this.agenceRepository = agenceRepository;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (agenceRepository.findAgence().isPresent()) {
            return;
        }

        Gerant gerant = new Gerant(UUID.randomUUID(), "Dupont", "Jean");
        Agence agence = new Agence("AG001", LocalDate.of(2026, 1, 1), gerant);

        Conseiller claire = new Conseiller(UUID.randomUUID(), "Martin", "Claire");
        claire.assignerClient(Client.creer("Durand", "Alice", "10 rue de la Paix", "75002", "Paris", "0611223344"));
        claire.assignerClient(Client.creer("Bernard", "Luc", "5 avenue Victor Hugo", "69002", "Lyon", "0622334455"));

        Conseiller thomas = new Conseiller(UUID.randomUUID(), "Lefevre", "Thomas");
        thomas.assignerClient(Client.creer("Moreau", "Sophie", "18 boulevard Haussmann", "75009", "Paris", "0633445566"));
        thomas.assignerClient(Client.creer("Petit", "Marc", "3 place Bellecour", "69002", "Lyon", "0644556677"));

        agence.ajouterConseiller(claire);
        agence.ajouterConseiller(thomas);

        agenceRepository.save(agence);
    }
}
