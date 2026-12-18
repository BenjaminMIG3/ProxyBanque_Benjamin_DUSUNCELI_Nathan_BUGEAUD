// Modification : Benjamin — 2026-12-18 12:04 — création du mapper AgenceMapper
package com.proxibanque.si.infrastructure.persistence.jpa.agence;

import com.proxibanque.si.domain.agence.Agence;
import com.proxibanque.si.domain.agence.Conseiller;
import com.proxibanque.si.domain.agence.Gerant;
import com.proxibanque.si.domain.client.Client;
import com.proxibanque.si.infrastructure.persistence.jpa.client.ClientEntity;
import com.proxibanque.si.infrastructure.persistence.jpa.client.ClientMapper;
import com.proxibanque.si.infrastructure.persistence.jpa.client.SpringDataClientRepository;

import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

public final class AgenceMapper {

    private AgenceMapper() {
    }

    public static AgenceEntity toNouvelleEntity(Agence agence, SpringDataClientRepository clientRepository) {
        AgenceEntity entity = new AgenceEntity();
        entity.setId(agence.getId());
        entity.setDateCreation(agence.getDateCreation());
        mettreAJour(entity, agence, clientRepository);
        return entity;
    }

    public static void mettreAJour(AgenceEntity entity, Agence agence, SpringDataClientRepository clientRepository) {
        entity.setDateCreation(agence.getDateCreation());

        Gerant gerant = agence.getGerant();
        GerantEntity gerantEntity = entity.getGerant() != null ? entity.getGerant() : new GerantEntity();
        gerantEntity.setId(gerant.id());
        gerantEntity.setNom(gerant.nom());
        gerantEntity.setPrenom(gerant.prenom());
        entity.setGerant(gerantEntity);

        Map<UUID, ConseillerEntity> existants = entity.getConseillers().stream()
                .collect(Collectors.toMap(ConseillerEntity::getId, Function.identity()));

        for (Conseiller conseiller : agence.getConseillers()) {
            ConseillerEntity ce = existants.get(conseiller.getId());
            if (ce == null) {
                ce = new ConseillerEntity();
                ce.setId(conseiller.getId());
                ce.setAgence(entity);
                entity.getConseillers().add(ce);
            }
            ce.setNom(conseiller.getNom());
            ce.setPrenom(conseiller.getPrenom());
            synchroniserClients(ce, conseiller, clientRepository);
        }
    }

    private static void synchroniserClients(ConseillerEntity ce,
                                            Conseiller conseiller,
                                            SpringDataClientRepository clientRepository) {
        Map<UUID, ClientEntity> dejaRattaches = ce.getClients().stream()
                .collect(Collectors.toMap(ClientEntity::getId, Function.identity()));

        for (Client client : conseiller.getClients()) {
            ClientEntity clientEntity = dejaRattaches.get(client.getId());
            if (clientEntity == null) {
                clientEntity = clientRepository.findById(client.getId())
                        .orElseGet(() -> ClientMapper.toNouvelleEntity(client));
                clientEntity.setConseiller(ce);
                ce.getClients().add(clientEntity);
            }
            ClientMapper.mettreAJour(clientEntity, client);
        }
    }

    public static Agence toDomain(AgenceEntity entity) {
        GerantEntity ge = entity.getGerant();
        Gerant gerant = new Gerant(ge.getId(), ge.getNom(), ge.getPrenom());
        Agence agence = new Agence(entity.getId(), entity.getDateCreation(), gerant);

        for (ConseillerEntity ce : entity.getConseillers()) {
            Conseiller conseiller = new Conseiller(ce.getId(), ce.getNom(), ce.getPrenom());
            for (ClientEntity clientEntity : ce.getClients()) {
                conseiller.assignerClient(ClientMapper.toDomain(clientEntity));
            }
            agence.ajouterConseiller(conseiller);
        }
        return agence;
    }
}
