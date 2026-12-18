// Modification : Benjamin — 2026-12-18 11:40 — création de la commande ModifierClientCommand
package com.proxibanque.si.application.port.in;

public record ModifierClientCommand(
        String nom,
        String prenom,
        String adresse,
        String codePostal,
        String ville,
        String telephone
) {
}
