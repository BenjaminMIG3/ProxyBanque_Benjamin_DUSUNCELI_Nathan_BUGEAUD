// Modification : Nathan — 2026-12-18 11:58 — création de la config des services de Nathan (séparée de BeanConfiguration de Benjamin)
package com.proxibanque.si.infrastructure.config;

import com.proxibanque.si.application.credit.CreditService;
import com.proxibanque.si.application.port.in.EffectuerVirementUseCase;
import com.proxibanque.si.application.port.in.SimulerCreditUseCase;
import com.proxibanque.si.application.port.out.CompteRepositoryPort;
import com.proxibanque.si.application.port.out.TransactionRunner;
import com.proxibanque.si.application.virement.VirementService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// Les services n'ont pas d'annotation Spring : on les déclare ici
// CompteService sera ajouté quand ClientRepositoryPort aura son adapter JPA (partie de Benjamin)
@Configuration
public class CompteBeanConfiguration {

    @Bean
    EffectuerVirementUseCase effectuerVirementUseCase(CompteRepositoryPort compteRepository, TransactionRunner tx) {
        return new VirementService(compteRepository, tx);
    }

    @Bean
    SimulerCreditUseCase simulerCreditUseCase() {
        return new CreditService();
    }
}
