// Modification : Nathan — 2026-12-18 11:23 — création de l'exception (409)
// Modification : Nathan — 2026-12-18 11:31 — hérite directement de RuntimeException (pas de REST, plus de codes HTTP)
package com.proxibanque.si.domain.compte;

import java.util.UUID;

// un client a au max 1 compte courant et 1 compte épargne
public class CompteDejaExistantException extends RuntimeException {

    public CompteDejaExistantException(UUID clientId, String typeCompte) {
        super("Le client " + clientId + " possède déjà un " + typeCompte);
    }
}
