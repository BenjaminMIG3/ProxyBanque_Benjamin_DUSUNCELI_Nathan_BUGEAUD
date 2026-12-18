// Modification : Benjamin — 2026-12-18 12:04 — création du repository SpringDataConseillerRepository
package com.proxibanque.si.infrastructure.persistence.jpa.agence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface SpringDataConseillerRepository extends JpaRepository<ConseillerEntity, UUID> {
}
