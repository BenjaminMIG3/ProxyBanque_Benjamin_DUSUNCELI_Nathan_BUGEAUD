// Modification : Benjamin — 2026-12-18 11:40 — création du port d'entrée AuditerAgenceUseCase
package com.proxibanque.si.application.port.in;

import com.proxibanque.si.domain.audit.RapportAudit;

public interface AuditerAgenceUseCase {

    RapportAudit auditerAgence();
}
