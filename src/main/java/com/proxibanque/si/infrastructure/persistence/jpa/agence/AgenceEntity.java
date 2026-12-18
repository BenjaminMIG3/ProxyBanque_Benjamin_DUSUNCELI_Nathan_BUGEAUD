// Modification : Benjamin — 2026-12-18 12:04 — création de l'entité JPA AgenceEntity
package com.proxibanque.si.infrastructure.persistence.jpa.agence;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// pas de orphanRemoval ni de cascade REMOVE
@Entity
@Table(name = "agence")
public class AgenceEntity {

    @Id
    @Column(length = 5)
    private String id;

    @Column(name = "date_creation", nullable = false)
    private LocalDate dateCreation;

    @OneToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "gerant_id", nullable = false)
    private GerantEntity gerant;

    @OneToMany(mappedBy = "agence", cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private List<ConseillerEntity> conseillers = new ArrayList<>();

    protected AgenceEntity() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public LocalDate getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(LocalDate dateCreation) {
        this.dateCreation = dateCreation;
    }

    public GerantEntity getGerant() {
        return gerant;
    }

    public void setGerant(GerantEntity gerant) {
        this.gerant = gerant;
    }

    public List<ConseillerEntity> getConseillers() {
        return conseillers;
    }
}
