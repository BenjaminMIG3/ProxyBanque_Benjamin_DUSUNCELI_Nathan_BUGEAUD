// Modification : Nathan — 2026-12-18 11:19 — création du port d'entrée crédit
package com.proxibanque.si.application.port.in;

import com.proxibanque.si.domain.credit.SimulationCredit;

public interface SimulerCreditUseCase {

    SimulationCredit simulerCredit(SimulationCreditCommand command);
}
