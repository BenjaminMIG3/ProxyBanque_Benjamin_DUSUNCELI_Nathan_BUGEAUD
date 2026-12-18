// Modification : Nathan — 2026-12-18 11:23 — création du port de sortie des cartes
// Modification : Nathan — 2026-12-18 11:30 — commentaires évidents retirés (AGENTS.md)
package com.proxibanque.si.application.port.out;

import com.proxibanque.si.domain.carte.CarteBancaire;

import java.util.List;
import java.util.UUID;

public interface CarteRepositoryPort {

    CarteBancaire save(CarteBancaire carte);

    void saveAll(List<CarteBancaire> cartes);

    List<CarteBancaire> findByNumeroCompte(String numeroCompte);

    List<CarteBancaire> findByClientId(UUID clientId);
}
