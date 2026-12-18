// Modification : Nathan — 2026-12-18 11:58 — création du repository Spring Data des cartes
package com.proxibanque.si.infrastructure.persistence.jpa.carte;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface SpringDataCarteRepository extends JpaRepository<CarteBancaireEntity, String> {

    List<CarteBancaireEntity> findByCompteNumeroCompte(String numeroCompte);

    List<CarteBancaireEntity> findByCompteClientId(UUID clientId);
}
