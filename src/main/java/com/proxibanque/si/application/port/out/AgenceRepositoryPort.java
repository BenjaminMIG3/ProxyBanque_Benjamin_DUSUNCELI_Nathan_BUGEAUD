// Modification : Benjamin — 2026-12-18 11:40 — création du port de sortie AgenceRepositoryPort
package com.proxibanque.si.application.port.out;

import com.proxibanque.si.domain.agence.Agence;

import java.util.Optional;

public interface AgenceRepositoryPort {

    Optional<Agence> findAgence();

    Agence save(Agence agence);
}
