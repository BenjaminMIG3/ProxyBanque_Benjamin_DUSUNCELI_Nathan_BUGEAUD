// Modification : Nathan — 2026-12-18 11:59 — création des tests @DataJpaTest de JpaCarteAdapter
package com.proxibanque.si.infrastructure.persistence.jpa.carte;

import com.proxibanque.si.domain.carte.CarteBancaire;
import com.proxibanque.si.domain.carte.CarteNonTrouveException;
import com.proxibanque.si.domain.carte.StatutCarte;
import com.proxibanque.si.domain.carte.TypeCarte;
import com.proxibanque.si.domain.compte.CompteCourant;
import com.proxibanque.si.domain.compte.CompteEpargne;
import com.proxibanque.si.infrastructure.persistence.jpa.compte.JpaCompteAdapter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@ActiveProfiles("test")
@Import({JpaCarteAdapter.class, JpaCompteAdapter.class})
class JpaCarteAdapterTest {

    @Autowired
    private JpaCarteAdapter adapter;

    @Autowired
    private JpaCompteAdapter compteAdapter;

    @Autowired
    private TestEntityManager entityManager;

    private final UUID clientId = UUID.randomUUID();

    // 1 carte sur le compte courant, 1 sur le compte épargne
    @BeforeEach
    void setUp() {
        CompteCourant courant = CompteCourant.ouvrir("11111111111", clientId);
        courant.associerCarte(CarteBancaire.emettre("1111222233334444", TypeCarte.VISA_ELECTRON));
        compteAdapter.save(courant);

        CompteEpargne epargne = CompteEpargne.ouvrir("22222222222", clientId);
        epargne.associerCarte(CarteBancaire.emettre("5555666677778888", TypeCarte.VISA_PREMIER));
        compteAdapter.save(epargne);

        entityManager.flush();
        entityManager.clear();
    }

    @Test
    void findByNumeroCompteRenvoieLesCartesDuCompte() {
        List<CarteBancaire> cartes = adapter.findByNumeroCompte("11111111111");

        assertThat(cartes).extracting(CarteBancaire::getNumeroCarte).containsExactly("1111222233334444");
    }

    @Test
    void findByClientIdRenvoieToutesLesCartesDuClient() {
        List<CarteBancaire> cartes = adapter.findByClientId(clientId);

        assertThat(cartes).hasSize(2);
    }

    @Test
    void saveAllMetAJourLeStatut() {
        List<CarteBancaire> cartes = adapter.findByClientId(clientId);
        for (CarteBancaire carte : cartes) {
            carte.desactiver();
        }

        adapter.saveAll(cartes);
        entityManager.flush();
        entityManager.clear();

        assertThat(adapter.findByClientId(clientId))
                .extracting(CarteBancaire::getStatut)
                .containsOnly(StatutCarte.DESACTIVEE);
    }

    @Test
    void sauverUneCarteInconnueEstRefuse() {
        CarteBancaire inconnue = CarteBancaire.emettre("0000000000000000", TypeCarte.VISA_ELECTRON);

        assertThatThrownBy(() -> adapter.save(inconnue)).isInstanceOf(CarteNonTrouveException.class);
    }
}
