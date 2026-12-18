// Modification : Nathan — 2026-12-18 11:30 — création de l'exception clôture avec solde non nul (422)
// Modification : Nathan — 2026-12-18 11:31 — hérite directement de RuntimeException (pas de REST, plus de codes HTTP)
package com.proxibanque.si.domain.compte;

import java.math.BigDecimal;

// on ne clôture qu'un compte à 0 : le conseiller doit d'abord virer ou régulariser le solde
public class CompteNonSoldeException extends RuntimeException {

    public CompteNonSoldeException(String numeroCompte, BigDecimal solde) {
        super("Le compte " + numeroCompte + " ne peut pas être clôturé, solde restant : " + solde);
    }
}
