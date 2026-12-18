// Modification : Nathan — 2026-12-18 11:23 — création de la commande de virement
// Modification : Nathan — 2026-12-18 11:30 — commentaires évidents retirés (AGENTS.md)
package com.proxibanque.si.application.port.in;

import java.math.BigDecimal;

public record VirementCommand(String numeroCompteSource, String numeroCompteDestination, BigDecimal montant) {
}
