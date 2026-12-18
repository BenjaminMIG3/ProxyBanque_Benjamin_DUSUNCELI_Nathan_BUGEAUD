// Modification : Nathan — 2026-12-18 11:19 — création de la commande d'association de carte
package com.proxibanque.si.application.port.in;

import com.proxibanque.si.domain.carte.TypeCarte;

public record AssocierCarteCommand(TypeCarte typeCarte) {
}
