// Modification : Benjamin — 2026-12-18 12:04 — création du repository SpringDataAgenceRepository
package com.proxibanque.si.infrastructure.persistence.jpa.agence;

import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataAgenceRepository extends JpaRepository<AgenceEntity, String> {
}
