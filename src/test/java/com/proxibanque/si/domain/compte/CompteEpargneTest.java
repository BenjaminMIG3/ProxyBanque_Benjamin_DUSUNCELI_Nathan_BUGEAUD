// Modification : Nathan — 2026-12-18 11:24 — création des tests du compte épargne
package com.proxibanque.si.domain.compte;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CompteEpargneTest {

    @Test
    void unNouveauCompteAUnTauxDe3Pourcent() {
        CompteEpargne compte = CompteEpargne.ouvrir("12345678901", UUID.randomUUID());

        assertThat(compte.getTauxRemuneration()).isEqualByComparingTo("0.03");
        assertThat(compte.getSolde()).isEqualByComparingTo("0");
    }

    @Test
    void onPeutDebiterToutLeSolde() {
        CompteEpargne compte = CompteEpargne.ouvrir("12345678901", UUID.randomUUID());
        compte.crediter(new BigDecimal("100"));

        compte.debiter(new BigDecimal("100"));

        assertThat(compte.getSolde()).isEqualByComparingTo("0");
    }

    @Test
    void pasDeDecouvertSurUnCompteEpargne() {
        CompteEpargne compte = CompteEpargne.ouvrir("12345678901", UUID.randomUUID());
        compte.crediter(new BigDecimal("100"));

        assertThatThrownBy(() -> compte.debiter(new BigDecimal("100.01")))
                .isInstanceOf(SoldeInsuffisantException.class);
        assertThat(compte.getSolde()).isEqualByComparingTo("100");
    }
}
