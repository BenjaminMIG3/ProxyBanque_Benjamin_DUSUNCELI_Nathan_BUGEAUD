// Modification : Benjamin — 2026-12-18 11:40 — création de la commande CreerClientCommand
package com.proxibanque.si.application.port.in;

import java.util.UUID;

public record CreerClientCommand(
        UUID conseillerId,
        String nom,
        String prenom,
        String adresse,
        String codePostal,
        String ville,
        String telephone
) {
}
