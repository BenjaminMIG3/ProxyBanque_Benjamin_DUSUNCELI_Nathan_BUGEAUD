// Modification : Benjamin — 2026-12-18 12:04 — création du repository SpringDataClientRepository
package com.proxibanque.si.infrastructure.persistence.jpa.client;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface SpringDataClientRepository extends JpaRepository<ClientEntity, UUID> {
}
