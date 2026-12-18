// Modification : Benjamin — 2026-12-18 11:40 — création de l'exception ClientClotureException
package com.proxibanque.si.domain.client;

import java.util.UUID;

public class ClientClotureException extends RuntimeException {

    public ClientClotureException(UUID clientId) {
        super("Le client " + clientId + " est clôturé");
    }
}
