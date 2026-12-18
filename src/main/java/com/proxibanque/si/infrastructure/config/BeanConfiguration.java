// Modification : Benjamin — 2026-12-18 12:04 — déclaration des beans ClientService et AuditService
package com.proxibanque.si.infrastructure.config;

import com.proxibanque.si.application.audit.AuditService;
import com.proxibanque.si.application.client.ClientService;
import com.proxibanque.si.application.port.in.AuditerAgenceUseCase;
import com.proxibanque.si.application.port.in.GererClientUseCase;
import com.proxibanque.si.application.port.out.AgenceRepositoryPort;
import com.proxibanque.si.application.port.out.CarteRepositoryPort;
import com.proxibanque.si.application.port.out.ClientRepositoryPort;
import com.proxibanque.si.application.port.out.CompteRepositoryPort;
import com.proxibanque.si.application.port.out.TransactionRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BeanConfiguration {

    @Bean
    GererClientUseCase gererClientUseCase(AgenceRepositoryPort agenceRepository,
                                          ClientRepositoryPort clientRepository,
                                          CompteRepositoryPort compteRepository,
                                          CarteRepositoryPort carteRepository,
                                          TransactionRunner tx) {
        return new ClientService(agenceRepository, clientRepository, compteRepository, carteRepository, tx);
    }

    @Bean
    AuditerAgenceUseCase auditerAgenceUseCase(AgenceRepositoryPort agenceRepository,
                                              ClientRepositoryPort clientRepository,
                                              CompteRepositoryPort compteRepository,
                                              TransactionRunner tx) {
        return new AuditService(agenceRepository, clientRepository, compteRepository, tx);
    }
}
