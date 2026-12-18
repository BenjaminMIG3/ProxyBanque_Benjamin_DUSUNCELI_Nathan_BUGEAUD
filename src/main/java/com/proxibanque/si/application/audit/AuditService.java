// Modification : Benjamin — 2026-12-18 11:40 — création du service applicatif AuditService
package com.proxibanque.si.application.audit;

import com.proxibanque.si.application.port.in.AuditerAgenceUseCase;
import com.proxibanque.si.application.port.out.AgenceRepositoryPort;
import com.proxibanque.si.application.port.out.ClientRepositoryPort;
import com.proxibanque.si.application.port.out.CompteRepositoryPort;
import com.proxibanque.si.application.port.out.TransactionRunner;
import com.proxibanque.si.domain.agence.AgenceNonTrouveeException;
import com.proxibanque.si.domain.audit.AnomalieAudit;
import com.proxibanque.si.domain.audit.RapportAudit;
import com.proxibanque.si.domain.client.Client;
import com.proxibanque.si.domain.compte.Compte;

import java.math.BigDecimal;

public class AuditService implements AuditerAgenceUseCase {

    private final AgenceRepositoryPort agenceRepository;
    private final ClientRepositoryPort clientRepository;
    private final CompteRepositoryPort compteRepository;
    private final TransactionRunner tx;

    public AuditService(AgenceRepositoryPort agenceRepository,
                        ClientRepositoryPort clientRepository,
                        CompteRepositoryPort compteRepository,
                        TransactionRunner tx) {
        this.agenceRepository = agenceRepository;
        this.clientRepository = clientRepository;
        this.compteRepository = compteRepository;
        this.tx = tx;
    }

    @Override
    public RapportAudit auditerAgence() {
        return tx.executeReadOnly(() -> {
            agenceRepository.findAgence()
                    .orElseThrow(() -> new AgenceNonTrouveeException("Aucune agence configurée"));

            RapportAudit rapport = new RapportAudit();
            for (Client client : clientRepository.findAll()) {
                if (!client.estActif()) {
                    continue;
                }
                for (Compte compte : compteRepository.findByClientId(client.getId())) {
                    if (compte.estActif()) {
                        verifierCompte(compte, rapport);
                    }
                }
            }
            return rapport;
        });
    }

    private void verifierCompte(Compte compte, RapportAudit rapport) {
        BigDecimal solde = compte.getSolde();
        if (solde.compareTo(RapportAudit.SEUIL_ENTREPRISE.negate()) < 0) {
            rapport.ajouterAnomalie(new AnomalieAudit(compte.getNumeroCompte(), solde, RapportAudit.SEUIL_ENTREPRISE));
        } else if (solde.compareTo(RapportAudit.SEUIL_PARTICULIER.negate()) < 0) {
            rapport.ajouterAnomalie(new AnomalieAudit(compte.getNumeroCompte(), solde, RapportAudit.SEUIL_PARTICULIER));
        }
    }
}
