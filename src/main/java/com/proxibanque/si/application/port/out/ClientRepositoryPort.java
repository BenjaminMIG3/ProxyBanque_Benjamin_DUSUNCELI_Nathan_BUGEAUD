// Modification : Benjamin — 2026-12-18 11:40 — création du port de sortie ClientRepositoryPort (sans suppression physique)
package com.proxibanque.si.application.port.out;

import com.proxibanque.si.domain.client.Client;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

// Pas de deleteById : un client est clôturé logiquement via client.cloturer() puis save(client)
public interface ClientRepositoryPort {

    Client save(Client client);

    Optional<Client> findById(UUID clientId);

    List<Client> findAll();
}
