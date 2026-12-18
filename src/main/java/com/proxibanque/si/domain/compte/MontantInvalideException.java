// Modification : Nathan — 2026-12-18 11:23 — création de l'exception (422)
// Modification : Nathan — 2026-12-18 11:30 — commentaires évidents retirés (AGENTS.md)
// Modification : Nathan — 2026-12-18 11:31 — hérite directement de RuntimeException (pas de REST, plus de codes HTTP)
package com.proxibanque.si.domain.compte;

import java.math.BigDecimal;

public class MontantInvalideException extends RuntimeException {

    public MontantInvalideException(BigDecimal montant) {
        super("Montant invalide : " + montant);
    }
}
