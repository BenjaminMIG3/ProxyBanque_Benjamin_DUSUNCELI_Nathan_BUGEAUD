// Modification : Nathan — 2026-12-18 11:24 — création des tests du compte courant
// Modification : Nathan — 2026-12-18 11:30 — ajout des tests de la clôture
// Modification : Nathan — 2026-12-18 11:35 — tests adaptés au statut ACTIF
package com.proxibanque.si.domain.compte;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CompteCourantTest {

    private CompteCourant nouveauCompte() {
        return CompteCourant.ouvrir("12345678901", UUID.randomUUID());
    }

    @Test
    void unNouveauCompteAUnSoldeA0EtUnDecouvertDe1000() {
        CompteCourant compte = nouveauCompte();

        assertThat(compte.getSolde()).isEqualByComparingTo("0");
        assertThat(compte.getAutorisationDecouvert()).isEqualByComparingTo("1000");
    }

    @Test
    void crediterAjouteAuSolde() {
        CompteCourant compte = nouveauCompte();

        compte.crediter(new BigDecimal("200"));

        assertThat(compte.getSolde()).isEqualByComparingTo("200");
    }

    @Test
    void onPeutDebiterJusquAuDecouvert() {
        CompteCourant compte = nouveauCompte();

        compte.debiter(new BigDecimal("1000"));

        assertThat(compte.getSolde()).isEqualByComparingTo("-1000");
    }

    @Test
    void debiterAuDelaDuDecouvertEstRefuse() {
        CompteCourant compte = nouveauCompte();

        assertThatThrownBy(() -> compte.debiter(new BigDecimal("1000.01")))
                .isInstanceOf(SoldeInsuffisantException.class);
        // le solde ne doit pas avoir bougé
        assertThat(compte.getSolde()).isEqualByComparingTo("0");
    }

    @Test
    void unMontantNegatifEstRefuse() {
        CompteCourant compte = nouveauCompte();

        assertThatThrownBy(() -> compte.debiter(new BigDecimal("-5")))
                .isInstanceOf(MontantInvalideException.class);
        assertThatThrownBy(() -> compte.crediter(BigDecimal.ZERO))
                .isInstanceOf(MontantInvalideException.class);
    }

    @Test
    void modifierDecouvertChangeLaLimite() {
        CompteCourant compte = nouveauCompte();

        compte.modifierDecouvert(new BigDecimal("2000"));
        compte.debiter(new BigDecimal("1500"));

        assertThat(compte.getSolde()).isEqualByComparingTo("-1500");
    }

    @Test
    void unDecouvertNegatifEstRefuse() {
        CompteCourant compte = nouveauCompte();

        assertThatThrownBy(() -> compte.modifierDecouvert(new BigDecimal("-1")))
                .isInstanceOf(MontantInvalideException.class);
    }

    @Test
    void cloturerUnCompteASoldeNul() {
        CompteCourant compte = nouveauCompte();

        compte.cloturer();

        assertThat(compte.estActif()).isFalse();
        assertThat(compte.getStatut()).isEqualTo(StatutCompte.CLOTURE);
        assertThat(compte.getDateCloture()).isNotNull();
    }

    @Test
    void impossibleDeCloturerUnCompteAvecDeLArgent() {
        CompteCourant compte = nouveauCompte();
        compte.crediter(new BigDecimal("10"));

        assertThatThrownBy(compte::cloturer).isInstanceOf(CompteNonSoldeException.class);
        assertThat(compte.estActif()).isTrue();
    }

    @Test
    void unCompteClotureRefuseLesOperations() {
        CompteCourant compte = nouveauCompte();
        compte.cloturer();

        assertThatThrownBy(() -> compte.crediter(new BigDecimal("10"))).isInstanceOf(CompteClotureException.class);
        assertThatThrownBy(() -> compte.debiter(new BigDecimal("10"))).isInstanceOf(CompteClotureException.class);
        assertThatThrownBy(() -> compte.modifierDecouvert(BigDecimal.ZERO)).isInstanceOf(CompteClotureException.class);
    }
}
