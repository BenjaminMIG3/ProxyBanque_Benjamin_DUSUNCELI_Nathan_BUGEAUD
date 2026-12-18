// Modification : Nathan — 2026-12-18 11:23 — création de l'exception (404)
// Modification : Nathan — 2026-12-18 11:31 — hérite directement de RuntimeException (pas de REST, plus de codes HTTP)
package com.proxibanque.si.domain.compte;

public class CompteNonTrouveException extends RuntimeException {

    public CompteNonTrouveException(String numeroCompte) {
        super("Compte introuvable : " + numeroCompte);
    }
}
