// Modification : Nathan — 2026-12-18 11:24 — création des tests de la carte bancaire
// Modification : Nathan — 2026-12-18 11:30 — test adapté à cloturer()
package com.proxibanque.si.domain.carte;

import com.proxibanque.si.domain.compte.CompteCourant;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CarteBancaireTest {

    @Test
    void uneNouvelleCarteEstActive() {
        CarteBancaire carte = CarteBancaire.emettre("1234567812345678", TypeCarte.VISA_ELECTRON);

        assertThat(carte.estActive()).isTrue();
        assertThat(carte.getStatut()).isEqualTo(StatutCarte.ACTIVE);
    }

    @Test
    void desactiverPasseLaCarteEnDesactivee() {
        CarteBancaire carte = CarteBancaire.emettre("1234567812345678", TypeCarte.VISA_PREMIER);

        carte.desactiver();
        carte.desactiver(); // 2 fois ne doit pas planter

        assertThat(carte.getStatut()).isEqualTo(StatutCarte.DESACTIVEE);
    }

    @Test
    void unTypeDeCarteEstObligatoire() {
        assertThatThrownBy(() -> CarteBancaire.emettre("1234567812345678", null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void cloturerLeCompteDesactiveToutesSesCartes() {
        CompteCourant compte = CompteCourant.ouvrir("12345678901", UUID.randomUUID());
        compte.associerCarte(CarteBancaire.emettre("1111", TypeCarte.VISA_ELECTRON));
        compte.associerCarte(CarteBancaire.emettre("2222", TypeCarte.VISA_PREMIER));

        compte.cloturer();

        assertThat(compte.getCartes()).hasSize(2).noneMatch(CarteBancaire::estActive);
    }
}
