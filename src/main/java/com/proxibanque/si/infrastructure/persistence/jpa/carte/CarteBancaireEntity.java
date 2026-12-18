// Modification : Nathan — 2026-12-18 11:58 — création de l'entité JPA des cartes (rattachement obligatoire à un compte)
package com.proxibanque.si.infrastructure.persistence.jpa.carte;

import com.proxibanque.si.domain.carte.StatutCarte;
import com.proxibanque.si.domain.carte.TypeCarte;
import com.proxibanque.si.infrastructure.persistence.jpa.compte.CompteEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "carte_bancaire")
public class CarteBancaireEntity {

    @Id
    @Column(name = "numero_carte", length = 16)
    private String numeroCarte;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_carte", nullable = false, length = 20)
    private TypeCarte typeCarte;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private StatutCarte statut;

    // une carte est toujours rattachée à un compte (optional = false + nullable = false)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "numero_compte", nullable = false)
    private CompteEntity compte;

    protected CarteBancaireEntity() {
    }

    public CarteBancaireEntity(String numeroCarte, TypeCarte typeCarte, StatutCarte statut, CompteEntity compte) {
        this.numeroCarte = numeroCarte;
        this.typeCarte = typeCarte;
        this.statut = statut;
        this.compte = compte;
    }

    public String getNumeroCarte() {
        return numeroCarte;
    }

    public TypeCarte getTypeCarte() {
        return typeCarte;
    }

    public StatutCarte getStatut() {
        return statut;
    }

    public void setStatut(StatutCarte statut) {
        this.statut = statut;
    }
}
