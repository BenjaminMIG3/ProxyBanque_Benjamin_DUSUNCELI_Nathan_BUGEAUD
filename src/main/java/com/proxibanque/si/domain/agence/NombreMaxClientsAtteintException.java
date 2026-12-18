// Modification : Benjamin — 2026-12-18 11:40 — création de l'exception NombreMaxClientsAtteintException
package com.proxibanque.si.domain.agence;

import java.util.UUID;

public class NombreMaxClientsAtteintException extends RuntimeException {

    public NombreMaxClientsAtteintException(UUID conseillerId, int maxClients) {
        super("Le conseiller " + conseillerId + " a atteint la limite de " + maxClients + " clients");
    }
}
