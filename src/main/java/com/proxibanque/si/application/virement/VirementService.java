// Modification : Nathan — 2026-12-18 11:24 — création du service de virement
// Modification : Nathan — 2026-12-18 11:30 — commentaires évidents retirés (AGENTS.md)
package com.proxibanque.si.application.virement;

import com.proxibanque.si.application.port.in.EffectuerVirementUseCase;
import com.proxibanque.si.application.port.in.VirementCommand;
import com.proxibanque.si.application.port.out.CompteRepositoryPort;
import com.proxibanque.si.application.port.out.TransactionRunner;
import com.proxibanque.si.domain.compte.Compte;
import com.proxibanque.si.domain.compte.CompteNonTrouveException;

// Pas de @Service : le bean est déclaré dans BeanConfiguration
public class VirementService implements EffectuerVirementUseCase {

    private final CompteRepositoryPort compteRepository;
    private final TransactionRunner tx;

    public VirementService(CompteRepositoryPort compteRepository, TransactionRunner tx) {
        this.compteRepository = compteRepository;
        this.tx = tx;
    }

    @Override
    public void effectuerVirement(VirementCommand command) {
        // tout est dans une transaction : si le débit plante, rien n'est sauvegardé (rollback)
        tx.run(() -> {
            if (command.numeroCompteSource().equals(command.numeroCompteDestination())) {
                throw new IllegalArgumentException("Le compte source et le compte destination sont identiques");
            }

            Compte source = compteRepository.findByNumero(command.numeroCompteSource())
                    .orElseThrow(() -> new CompteNonTrouveException(command.numeroCompteSource()));
            Compte destination = compteRepository.findByNumero(command.numeroCompteDestination())
                    .orElseThrow(() -> new CompteNonTrouveException(command.numeroCompteDestination()));

            // c'est le domaine qui refuse (solde insuffisant, compte clôturé...)
            source.debiter(command.montant());
            destination.crediter(command.montant());

            compteRepository.save(source);
            compteRepository.save(destination);
        });
    }
}
