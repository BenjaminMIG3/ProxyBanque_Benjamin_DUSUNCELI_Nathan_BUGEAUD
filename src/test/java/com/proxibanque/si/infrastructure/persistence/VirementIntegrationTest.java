// Modification : Nathan — 2026-12-18 11:59 — création du test d'intégration du virement (vraie base H2 et vraies transactions)
package com.proxibanque.si.infrastructure.persistence;

import com.proxibanque.si.application.port.in.VirementCommand;
import com.proxibanque.si.application.virement.VirementService;
import com.proxibanque.si.domain.compte.CompteCourant;
import com.proxibanque.si.domain.compte.CompteEpargne;
import com.proxibanque.si.domain.compte.SoldeInsuffisantException;
import com.proxibanque.si.infrastructure.persistence.jpa.compte.JpaCompteAdapter;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

// NOT_SUPPORTED : on enlève la transaction automatique du test pour que ce soit
// le SpringTransactionRunner qui commite ou annule vraiment
@DataJpaTest
@ActiveProfiles("test")
@Import({JpaCompteAdapter.class, SpringTransactionRunner.class})
@Transactional(propagation = Propagation.NOT_SUPPORTED)
class VirementIntegrationTest {

    @Autowired
    private JpaCompteAdapter compteAdapter;

    @Autowired
    private SpringTransactionRunner tx;

    // numéros différents dans chaque test car les données restent en base entre les tests
    private void creerComptes(String numeroCourant, String numeroEpargne) {
        UUID clientId = UUID.randomUUID();
        CompteCourant courant = CompteCourant.ouvrir(numeroCourant, clientId);
        courant.crediter(new BigDecimal("500"));
        compteAdapter.save(courant);
        compteAdapter.save(CompteEpargne.ouvrir(numeroEpargne, clientId));
    }

    @Test
    void unVirementEstEnregistreEnBase() {
        creerComptes("10000000001", "10000000002");
        VirementService service = new VirementService(compteAdapter, tx);

        service.effectuerVirement(new VirementCommand("10000000001", "10000000002", new BigDecimal("200")));

        assertThat(compteAdapter.findByNumero("10000000001").orElseThrow().getSolde()).isEqualByComparingTo("300");
        assertThat(compteAdapter.findByNumero("10000000002").orElseThrow().getSolde()).isEqualByComparingTo("200");
    }

    @Test
    void unVirementRefuseNeModifieRienEnBase() {
        creerComptes("20000000001", "20000000002");
        VirementService service = new VirementService(compteAdapter, tx);

        assertThatThrownBy(() -> service.effectuerVirement(
                new VirementCommand("20000000001", "20000000002", new BigDecimal("1600"))))
                .isInstanceOf(SoldeInsuffisantException.class);

        assertThat(compteAdapter.findByNumero("20000000001").orElseThrow().getSolde()).isEqualByComparingTo("500");
        assertThat(compteAdapter.findByNumero("20000000002").orElseThrow().getSolde()).isEqualByComparingTo("0");
    }
}
