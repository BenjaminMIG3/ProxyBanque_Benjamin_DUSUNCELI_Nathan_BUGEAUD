// Modification : Nathan — 2026-12-18 11:23 — création du calcul de mensualité et coût total
// Modification : Nathan — 2026-12-18 11:30 — commentaires évidents retirés (AGENTS.md)
package com.proxibanque.si.domain.credit;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;

public record SimulationCredit(
        TypeCredit typeCredit,
        BigDecimal montant,
        int dureeMois,
        BigDecimal tauxAnnuelFixe,
        BigDecimal mensualite,
        BigDecimal coutTotal
) {

    // formule des mensualités constantes :
    // t = taux annuel / 12
    // mensualite = M * t / (1 - (1 + t)^-n)
    // coutTotal = mensualite * n - M  (= les intérêts)
    public static SimulationCredit calculer(TypeCredit type, BigDecimal montant, int dureeMois) {
        if (type == null) {
            throw new IllegalArgumentException("Le type de crédit est obligatoire");
        }
        if (montant == null || montant.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Le montant doit être positif");
        }
        if (dureeMois <= 0) {
            throw new IllegalArgumentException("La durée doit être positive");
        }

        MathContext mc = MathContext.DECIMAL64;

        BigDecimal t = type.getTauxAnnuelFixe().divide(BigDecimal.valueOf(12), mc);
        BigDecimal unPlusTPuissanceN = BigDecimal.ONE.add(t).pow(dureeMois, mc);
        BigDecimal unPlusTPuissanceMoinsN = BigDecimal.ONE.divide(unPlusTPuissanceN, mc);

        BigDecimal mensualite = montant.multiply(t)
                .divide(BigDecimal.ONE.subtract(unPlusTPuissanceMoinsN), mc)
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal coutTotal = mensualite.multiply(BigDecimal.valueOf(dureeMois))
                .subtract(montant)
                .setScale(2, RoundingMode.HALF_UP);

        return new SimulationCredit(type, montant, dureeMois, type.getTauxAnnuelFixe(), mensualite, coutTotal);
    }
}
