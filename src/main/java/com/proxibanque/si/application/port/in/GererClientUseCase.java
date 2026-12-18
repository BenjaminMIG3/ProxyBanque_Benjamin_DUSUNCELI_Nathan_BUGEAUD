// Modification : Benjamin — 2026-12-18 11:40 — création du port d'entrée GererClientUseCase
package com.proxibanque.si.application.port.in;

import com.proxibanque.si.domain.client.Client;

import java.util.UUID;

public interface GererClientUseCase {

    Client creerClient(CreerClientCommand command);

    Client consulterClient(UUID clientId);

    Client modifierClient(UUID clientId, ModifierClientCommand command);

    void supprimerClient(UUID clientId);
}
