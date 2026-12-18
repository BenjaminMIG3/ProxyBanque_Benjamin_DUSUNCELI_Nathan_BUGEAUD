// Modification : Benjamin — 2026-12-18 11:40 — création de l'exception ClientNonTrouveException
package com.proxibanque.si.domain.client;

import java.util.UUID;

public class ClientNonTrouveException extends RuntimeException {

    public ClientNonTrouveException(UUID clientId) {
        super("Client introuvable : " + clientId);
    }
}
