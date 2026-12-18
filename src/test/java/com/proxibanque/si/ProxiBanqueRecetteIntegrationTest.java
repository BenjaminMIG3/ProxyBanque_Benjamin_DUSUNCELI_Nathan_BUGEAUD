// Modification : Benjamin — 2026-12-18 12:14 — création du test d'intégration recette bout-en-bout
package com.proxibanque.si;

import com.proxibanque.si.application.port.in.AssocierCarteCommand;
import com.proxibanque.si.application.port.in.AuditerAgenceUseCase;
import com.proxibanque.si.application.port.in.CreerClientCommand;
import com.proxibanque.si.application.port.in.EffectuerVirementUseCase;
import com.proxibanque.si.application.port.in.GererClientUseCase;
import com.proxibanque.si.application.port.in.GererCompteUseCase;
import com.proxibanque.si.application.port.in.SimulationCreditCommand;
import com.proxibanque.si.application.port.in.SimulerCreditUseCase;
import com.proxibanque.si.application.port.in.VirementCommand;
import com.proxibanque.si.application.port.out.AgenceRepositoryPort;
import com.proxibanque.si.application.port.out.CarteRepositoryPort;
import com.proxibanque.si.application.port.out.CompteRepositoryPort;
import com.proxibanque.si.domain.agence.Agence;
import com.proxibanque.si.domain.agence.Conseiller;
import com.proxibanque.si.domain.agence.Gerant;
import com.proxibanque.si.domain.audit.RapportAudit;
import com.proxibanque.si.domain.carte.CarteBancaire;
import com.proxibanque.si.domain.carte.StatutCarte;
import com.proxibanque.si.domain.carte.TypeCarte;
import com.proxibanque.si.domain.client.Client;
import com.proxibanque.si.domain.client.StatutClient;
import com.proxibanque.si.domain.compte.Compte;
import com.proxibanque.si.domain.compte.CompteCourant;
import com.proxibanque.si.domain.compte.CompteEpargne;
import com.proxibanque.si.domain.compte.StatutCompte;
import com.proxibanque.si.domain.credit.SimulationCredit;
import com.proxibanque.si.domain.credit.TypeCredit;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class ProxiBanqueRecetteIntegrationTest {

    @Autowired
    private AgenceRepositoryPort agenceRepository;
    @Autowired
    private CompteRepositoryPort compteRepository;
    @Autowired
    private CarteRepositoryPort carteRepository;
    @Autowired
    private GererClientUseCase gererClientUseCase;
    @Autowired
    private GererCompteUseCase gererCompteUseCase;
    @Autowired
    private EffectuerVirementUseCase effectuerVirementUseCase;
    @Autowired
    private SimulerCreditUseCase simulerCreditUseCase;
    @Autowired
    private AuditerAgenceUseCase auditerAgenceUseCase;

    @Test
    void devraitRecetterTousLesCasDUsageBoutEnBout() {
        Conseiller conseiller = new Conseiller(UUID.randomUUID(), "Martin", "Claire");
        Agence agence = new Agence("AG999", LocalDate.of(2026, 1, 1),
                new Gerant(UUID.randomUUID(), "Dupont", "Jean"));
        agence.ajouterConseiller(conseiller);
        agenceRepository.save(agence);

        // 1. Création client (compte courant ouvert par défaut)
        Client client = gererClientUseCase.creerClient(new CreerClientCommand(
                conseiller.getId(), "Durand", "Alice", "10 rue Paix", "75002", "Paris", "0611223344"
        ));
        List<Compte> comptes = gererCompteUseCase.listerComptes(client.getId());
        assertThat(comptes).hasSize(1);
        CompteCourant courant = (CompteCourant) comptes.getFirst();

        // 2. Ouverture compte épargne & association carte
        CompteEpargne epargne = gererCompteUseCase.ouvrirCompteEpargne(client.getId());
        CarteBancaire carte = gererCompteUseCase.associerCarte(
                courant.getNumeroCompte(), new AssocierCarteCommand(TypeCarte.VISA_PREMIER));
        assertThat(carte.getStatut()).isEqualTo(StatutCarte.ACTIVE);

        // 3. Approvisionnement et virement compte à compte
        courant.crediter(new BigDecimal("1000"));
        compteRepository.save(courant);
        effectuerVirementUseCase.effectuerVirement(new VirementCommand(
                courant.getNumeroCompte(), epargne.getNumeroCompte(), new BigDecimal("400")
        ));
        assertThat(compteRepository.findByNumero(courant.getNumeroCompte()).orElseThrow().getSolde())
                .isEqualByComparingTo("600");
        assertThat(compteRepository.findByNumero(epargne.getNumeroCompte()).orElseThrow().getSolde())
                .isEqualByComparingTo("400");

        // 4. Audit : découvert > 5 000 € signalé, puis remis à 0
        gererCompteUseCase.modifierDecouvert(courant.getNumeroCompte(), new BigDecimal("10000"));
        CompteCourant courantDebit = (CompteCourant) compteRepository.findByNumero(courant.getNumeroCompte()).orElseThrow();
        courantDebit.debiter(new BigDecimal("6600"));
        compteRepository.save(courantDebit);

        RapportAudit rapport = auditerAgenceUseCase.auditerAgence();
        assertThat(rapport.isConforme()).isFalse();
        assertThat(rapport.getAnomalies()).hasSize(1);

        // 5. Simulation crédit
        SimulationCredit simulation = simulerCreditUseCase.simulerCredit(
                new SimulationCreditCommand(TypeCredit.IMMOBILIER, new BigDecimal("100000"), 120));
        assertThat(simulation.mensualite()).isPositive();

        // 6. Clôture logique client (soldes ramenés à 0 au préalable)
        CompteCourant courantASolder = (CompteCourant) compteRepository.findByNumero(courant.getNumeroCompte()).orElseThrow();
        courantASolder.crediter(new BigDecimal("6000"));
        compteRepository.save(courantASolder);
        CompteEpargne epargneASolder = (CompteEpargne) compteRepository.findByNumero(epargne.getNumeroCompte()).orElseThrow();
        epargneASolder.debiter(new BigDecimal("400"));
        compteRepository.save(epargneASolder);

        gererClientUseCase.supprimerClient(client.getId());

        assertThat(gererClientUseCase.consulterClient(client.getId()).getStatut()).isEqualTo(StatutClient.CLOTURE);
        assertThat(compteRepository.findByNumero(courant.getNumeroCompte()).orElseThrow().getStatut())
                .isEqualTo(StatutCompte.CLOTURE);
        assertThat(carteRepository.findByNumeroCompte(courant.getNumeroCompte()))
                .allMatch(c -> c.getStatut() == StatutCarte.DESACTIVEE);
    }
}
