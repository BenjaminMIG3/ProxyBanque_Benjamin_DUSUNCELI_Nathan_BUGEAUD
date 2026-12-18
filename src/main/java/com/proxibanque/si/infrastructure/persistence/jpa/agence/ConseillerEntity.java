// Modification : Benjamin — 2026-12-18 12:04 — création de l'entité JPA ConseillerEntity
package com.proxibanque.si.infrastructure.persistence.jpa.agence;

import com.proxibanque.si.infrastructure.persistence.jpa.client.ClientEntity;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

// pas de orphanRemoval ni de cascade REMOVE : conservation légale des clients
@Entity
@Table(name = "conseiller")
public class ConseillerEntity {

    @Id
    private UUID id;

    @Column(nullable = false)
    private String nom;

    @Column(nullable = false)
    private String prenom;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agence_id", nullable = false)
    private AgenceEntity agence;

    @OneToMany(mappedBy = "conseiller", cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private List<ClientEntity> clients = new ArrayList<>();

    protected ConseillerEntity() {
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public AgenceEntity getAgence() {
        return agence;
    }

    public void setAgence(AgenceEntity agence) {
        this.agence = agence;
    }

    public List<ClientEntity> getClients() {
        return clients;
    }
}
