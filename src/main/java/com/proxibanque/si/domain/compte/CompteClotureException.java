// Modification : Nathan — 2026-12-18 11:30 — création de l'exception compte clôturé (422)
// Modification : Nathan — 2026-12-18 11:31 — hérite directement de RuntimeException (pas de REST, plus de codes HTTP)
package com.proxibanque.si.domain.compte;

public class CompteClotureException extends RuntimeException {

    public CompteClotureException(String numeroCompte) {
        super("Le compte " + numeroCompte + " est clôturé");
    }
}
