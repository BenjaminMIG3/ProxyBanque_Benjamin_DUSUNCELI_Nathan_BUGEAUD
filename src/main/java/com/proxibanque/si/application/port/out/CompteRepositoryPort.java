// Modification : Nathan — 2026-12-18 11:23 — création du port de sortie des comptes
// Modification : Nathan — 2026-12-18 11:30 — retrait de deleteAllByClientId : pas de suppression physique (AGENTS.md)
package com.proxibanque.si.application.port.out;

import com.proxibanque.si.domain.compte.Compte;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

// Pas de delete : un compte se clôture (compte.cloturer() puis save), il n'est jamais supprimé
// Utilisé aussi par Benjamin (suppression client, audit)
public interface CompteRepositoryPort {

    Compte save(Compte compte);

    Optional<Compte> findByNumero(String numeroCompte);

    // renvoie aussi les comptes clôturés
    List<Compte> findByClientId(UUID clientId);
}
