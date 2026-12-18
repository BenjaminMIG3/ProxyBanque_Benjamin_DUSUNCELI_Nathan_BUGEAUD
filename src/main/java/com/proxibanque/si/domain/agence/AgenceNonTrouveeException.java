// Modification : Benjamin — 2026-12-18 11:40 — création de l'exception AgenceNonTrouveeException
package com.proxibanque.si.domain.agence;

public class AgenceNonTrouveeException extends RuntimeException {

    public AgenceNonTrouveeException(String message) {
        super(message);
    }
}
