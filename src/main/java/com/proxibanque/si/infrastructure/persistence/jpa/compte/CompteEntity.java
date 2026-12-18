// Modification : Nathan — 2026-12-18 11:58 — création de l'entité JPA des comptes (une seule table pour les 2 types)
package com.proxibanque.si.infrastructure.persistence.jpa.compte;

import com.proxibanque.si.domain.compte.StatutCompte;
import com.proxibanque.si.infrastructure.persistence.jpa.carte.CarteBancaireEntity;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

// SINGLE_TABLE : courant et épargne dans la table "compte", la colonne type_compte fait la différence
// pas de orphanRemoval ni de cascade REMOVE : rien n'est jamais supprimé
@Entity
@Table(name = "compte")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "type_compte")
public abstract class CompteEntity {

    @Id
    @Column(name = "numero_compte", length = 11)
    private String numeroCompte;

    // simple UUID : la table client appartient à la partie de Benjamin
    @Column(name = "client_id", nullable = false)
    private UUID clientId;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal solde;

    @Column(name = "date_ouverture", nullable = false)
    private LocalDate dateOuverture;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private StatutCompte statut;

    @Column(name = "date_cloture")
    private LocalDateTime dateCloture;

    @OneToMany(mappedBy = "compte", cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private List<CarteBancaireEntity> cartes = new ArrayList<>();

    protected CompteEntity() {
    }

    public String getNumeroCompte() {
        return numeroCompte;
    }

    public void setNumeroCompte(String numeroCompte) {
        this.numeroCompte = numeroCompte;
    }

    public UUID getClientId() {
        return clientId;
    }

    public void setClientId(UUID clientId) {
        this.clientId = clientId;
    }

    public BigDecimal getSolde() {
        return solde;
    }

    public void setSolde(BigDecimal solde) {
        this.solde = solde;
    }

    public LocalDate getDateOuverture() {
        return dateOuverture;
    }

    public void setDateOuverture(LocalDate dateOuverture) {
        this.dateOuverture = dateOuverture;
    }

    public StatutCompte getStatut() {
        return statut;
    }

    public void setStatut(StatutCompte statut) {
        this.statut = statut;
    }

    public LocalDateTime getDateCloture() {
        return dateCloture;
    }

    public void setDateCloture(LocalDateTime dateCloture) {
        this.dateCloture = dateCloture;
    }

    public List<CarteBancaireEntity> getCartes() {
        return cartes;
    }
}
