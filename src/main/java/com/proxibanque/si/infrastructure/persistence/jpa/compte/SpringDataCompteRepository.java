// Modification : Nathan — 2026-12-18 11:58 — création du repository Spring Data des comptes
package com.proxibanque.si.infrastructure.persistence.jpa.compte;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface SpringDataCompteRepository extends JpaRepository<CompteEntity, String> {

    // EntityGraph : on charge les cartes dans la même requête (évite le problème N+1, utilisé par l'audit)
    @EntityGraph(attributePaths = "cartes")
    List<CompteEntity> findByClientId(UUID clientId);
}
