// Modification : Nathan — 2026-12-18 11:19 — création du port d'entrée virement
package com.proxibanque.si.application.port.in;

public interface EffectuerVirementUseCase {

    void effectuerVirement(VirementCommand command);
}
