// Modification : Nathan — 2026-12-18 11:24 — création du service de simulation de crédit
// Modification : Nathan — 2026-12-18 11:30 — commentaires évidents retirés (AGENTS.md)
package com.proxibanque.si.application.credit;

import com.proxibanque.si.application.port.in.SimulationCreditCommand;
import com.proxibanque.si.application.port.in.SimulerCreditUseCase;
import com.proxibanque.si.domain.credit.SimulationCredit;

// Simple calcul, aucun port de sortie : rien n'est enregistré
public class CreditService implements SimulerCreditUseCase {

    @Override
    public SimulationCredit simulerCredit(SimulationCreditCommand command) {
        return SimulationCredit.calculer(command.typeCredit(), command.montant(), command.dureeMois());
    }
}
