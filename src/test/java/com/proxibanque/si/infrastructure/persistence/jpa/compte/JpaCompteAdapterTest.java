// Modification : Nathan — 2026-12-18 11:59 — création des tests @DataJpaTest de JpaCompteAdapter
package com.proxibanque.si.infrastructure.persistence.jpa.compte;

import com.proxibanque.si.domain.carte.CarteBancaire;
import com.proxibanque.si.domain.carte.StatutCarte;
import com.proxibanque.si.domain.carte.TypeCarte;
import com.proxibanque.si.domain.compte.Compte;
import com.proxibanque.si.domain.compte.CompteCourant;
import com.proxibanque.si.domain.compte.CompteEpargne;
import com.proxibanque.si.domain.compte.StatutCompte;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
@Import(JpaCompteAdapter.class)
class JpaCompteAdapterTest {

    @Autowired
    private JpaCompteAdapter adapter;

    @Autowired
    private TestEntityManager entityManager;

    private final UUID clientId = UUID.randomUUID();

    // flush + clear : on force la relecture depuis la base et pas depuis le cache JPA
    private Compte relire(String numero) {
        entityManager.flush();
        entityManager.clear();
        return adapter.findByNumero(numero).orElseThrow();
    }

    @Test
    void unCompteCourantEstEnregistreEtRelu() {
        CompteCourant compte = CompteCourant.ouvrir("11111111111", clientId);
        compte.crediter(new BigDecimal("500"));

        adapter.save(compte);
        Compte relu = relire("11111111111");

        assertThat(relu).isInstanceOf(CompteCourant.class);
        assertThat(relu.getSolde()).isEqualByComparingTo("500");
        assertThat(((CompteCourant) relu).getAutorisationDecouvert()).isEqualByComparingTo("1000");
        assertThat(relu.getStatut()).isEqualTo(StatutCompte.ACTIF);
    }

    @Test
    void unCompteEpargneGardeSonTaux() {
        adapter.save(CompteEpargne.ouvrir("22222222222", clientId));

        Compte relu = relire("22222222222");

        assertThat(relu).isInstanceOf(CompteEpargne.class);
        assertThat(((CompteEpargne) relu).getTauxRemuneration()).isEqualByComparingTo("0.03");
    }

    @Test
    void findByClientIdRenvoieLesComptesDuClient() {
        adapter.save(CompteCourant.ouvrir("11111111111", clientId));
        adapter.save(CompteEpargne.ouvrir("22222222222", clientId));
        adapter.save(CompteCourant.ouvrir("33333333333", UUID.randomUUID()));
        entityManager.flush();
        entityManager.clear();

        List<Compte> comptes = adapter.findByClientId(clientId);

        assertThat(comptes).extracting(Compte::getNumeroCompte)
                .containsExactlyInAnyOrder("11111111111", "22222222222");
    }

    @Test
    void uneCarteAssocieeEstEnregistreeAvecLeCompte() {
        CompteCourant compte = CompteCourant.ouvrir("11111111111", clientId);
        adapter.save(compte);
        compte.associerCarte(CarteBancaire.emettre("1234567812345678", TypeCarte.VISA_PREMIER));

        adapter.save(compte);
        Compte relu = relire("11111111111");

        assertThat(relu.getCartes()).hasSize(1);
        assertThat(relu.getCartes().get(0).getTypeCarte()).isEqualTo(TypeCarte.VISA_PREMIER);
    }

    @Test
    void laClotureEstEnregistreeEtLeCompteResteEnBase() {
        CompteCourant compte = CompteCourant.ouvrir("11111111111", clientId);
        compte.associerCarte(CarteBancaire.emettre("1234567812345678", TypeCarte.VISA_ELECTRON));
        adapter.save(compte);

        Compte relu = relire("11111111111");
        relu.cloturer();
        adapter.save(relu);
        Compte cloture = relire("11111111111");

        assertThat(cloture.getStatut()).isEqualTo(StatutCompte.CLOTURE);
        assertThat(cloture.getDateCloture()).isNotNull();
        assertThat(cloture.getCartes()).extracting(CarteBancaire::getStatut).containsExactly(StatutCarte.DESACTIVEE);
    }

    @Test
    void leNouveauDecouvertEstEnregistre() {
        CompteCourant compte = CompteCourant.ouvrir("11111111111", clientId);
        adapter.save(compte);
        compte.modifierDecouvert(new BigDecimal("2500"));

        adapter.save(compte);
        Compte relu = relire("11111111111");

        assertThat(((CompteCourant) relu).getAutorisationDecouvert()).isEqualByComparingTo("2500");
    }
}
