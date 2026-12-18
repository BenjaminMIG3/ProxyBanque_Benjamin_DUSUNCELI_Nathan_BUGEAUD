// Modification : Nathan — 2026-12-18 12:09 — création du seeder des comptes et cartes de démo (profil dev)
package com.proxibanque.si.infrastructure.config;

import com.proxibanque.si.application.port.in.AssocierCarteCommand;
import com.proxibanque.si.application.port.in.GererCompteUseCase;
import com.proxibanque.si.application.port.out.ClientRepositoryPort;
import com.proxibanque.si.application.port.out.CompteRepositoryPort;
import com.proxibanque.si.application.port.out.TransactionRunner;
import com.proxibanque.si.domain.carte.TypeCarte;
import com.proxibanque.si.domain.client.Client;
import com.proxibanque.si.domain.compte.CompteCourant;
import com.proxibanque.si.domain.compte.CompteEpargne;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

// Passe après AgenceDataSeeder (Order 2) : il faut que les clients existent déjà
@Component
@Profile("dev")
@Order(2)
public class CompteDataSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(CompteDataSeeder.class);

    private final ClientRepositoryPort clientRepository;
    private final CompteRepositoryPort compteRepository;
    private final GererCompteUseCase gererCompte;
    private final TransactionRunner tx;

    public CompteDataSeeder(ClientRepositoryPort clientRepository, CompteRepositoryPort compteRepository,
                            GererCompteUseCase gererCompte, TransactionRunner tx) {
        this.clientRepository = clientRepository;
        this.compteRepository = compteRepository;
        this.gererCompte = gererCompte;
        this.tx = tx;
    }

    @Override
    public void run(ApplicationArguments args) {
        tx.run(() -> {
            List<Client> clients = clientRepository.findAll();

            // déjà seedé : on ne recrée rien
            for (Client client : clients) {
                if (!compteRepository.findByClientId(client.getId()).isEmpty()) {
                    return;
                }
            }

            for (int i = 0; i < clients.size(); i++) {
                Client client = clients.get(i);
                boolean dernier = i == clients.size() - 1;

                // ouverture via le use case pour passer par les règles (client vérifié, 1 compte par type)
                CompteCourant courant = gererCompte.ouvrirCompteCourant(client.getId());
                if (dernier) {
                    // client à découvert au-delà de 5 000 € : l'audit doit le signaler
                    courant.modifierDecouvert(new BigDecimal("8000"));
                    courant.debiter(new BigDecimal("6000"));
                } else {
                    courant.crediter(new BigDecimal("1500"));
                }
                compteRepository.save(courant);
                gererCompte.associerCarte(courant.getNumeroCompte(), new AssocierCarteCommand(
                        i % 2 == 0 ? TypeCarte.VISA_ELECTRON : TypeCarte.VISA_PREMIER));

                // un client sur deux a aussi un compte épargne
                if (i % 2 == 0) {
                    CompteEpargne epargne = gererCompte.ouvrirCompteEpargne(client.getId());
                    epargne.crediter(new BigDecimal("10000"));
                    compteRepository.save(epargne);
                }
            }
            log.info("CompteDataSeeder : comptes et cartes créés pour {} clients", clients.size());
        });
    }
}
