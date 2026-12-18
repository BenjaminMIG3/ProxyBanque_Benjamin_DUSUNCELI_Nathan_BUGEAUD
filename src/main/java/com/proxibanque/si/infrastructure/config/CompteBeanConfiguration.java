// Modification : Nathan — 2026-12-18 11:58 — création de la config des services de Nathan (séparée de BeanConfiguration de Benjamin)
// Modification : Nathan — 2026-12-18 12:09 — déclaration de CompteService (ClientRepositoryPort a maintenant son adapter)
package com.proxibanque.si.infrastructure.config;

import com.proxibanque.si.application.compte.CompteService;
import com.proxibanque.si.application.credit.CreditService;
import com.proxibanque.si.application.port.in.EffectuerVirementUseCase;
import com.proxibanque.si.application.port.in.GererCompteUseCase;
import com.proxibanque.si.application.port.in.SimulerCreditUseCase;
import com.proxibanque.si.application.port.out.ClientRepositoryPort;
import com.proxibanque.si.application.port.out.CompteRepositoryPort;
import com.proxibanque.si.application.port.out.TransactionRunner;
import com.proxibanque.si.application.virement.VirementService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// Les services n'ont pas d'annotation Spring : on les déclare ici
@Configuration
public class CompteBeanConfiguration {

    @Bean
    GererCompteUseCase gererCompteUseCase(CompteRepositoryPort compteRepository,
                                          ClientRepositoryPort clientRepository,
                                          TransactionRunner tx) {
        return new CompteService(compteRepository, clientRepository, tx);
    }

    @Bean
    EffectuerVirementUseCase effectuerVirementUseCase(CompteRepositoryPort compteRepository, TransactionRunner tx) {
        return new VirementService(compteRepository, tx);
    }

    @Bean
    SimulerCreditUseCase simulerCreditUseCase() {
        return new CreditService();
    }
}
