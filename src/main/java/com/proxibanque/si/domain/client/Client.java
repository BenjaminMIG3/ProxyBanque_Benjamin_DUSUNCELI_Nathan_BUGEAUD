// Modification : Benjamin — 2026-12-18 11:40 — création de l'entité Client avec clôture logique
package com.proxibanque.si.domain.client;

import com.proxibanque.si.domain.compte.Compte;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

// Un client n'est jamais supprimé physiquement (conservation légale) : il est clôturé
public class Client {

    private final UUID id;
    private String nom;
    private String prenom;
    private String adresse;
    private String codePostal;
    private String ville;
    private String telephone;
    private StatutClient statut;
    private LocalDateTime dateCloture;
    private final List<Compte> comptes = new ArrayList<>();

    public Client(UUID id, String nom, String prenom, String adresse, String codePostal,
                  String ville, String telephone, StatutClient statut, LocalDateTime dateCloture) {
        this.id = Objects.requireNonNull(id, "L'identifiant du client est obligatoire");
        validerChamps(nom, prenom, adresse, codePostal, ville, telephone);
        this.nom = nom;
        this.prenom = prenom;
        this.adresse = adresse;
        this.codePostal = codePostal;
        this.ville = ville;
        this.telephone = telephone;
        this.statut = Objects.requireNonNull(statut, "Le statut du client est obligatoire");
        this.dateCloture = dateCloture;
    }

    public static Client creer(String nom, String prenom, String adresse, String codePostal,
                               String ville, String telephone) {
        return new Client(UUID.randomUUID(), nom, prenom, adresse, codePostal, ville,
                telephone, StatutClient.ACTIF, null);
    }

    public void modifierCoordonnees(String nom, String prenom, String adresse, String codePostal,
                                    String ville, String telephone) {
        verifierActif();
        validerChamps(nom, prenom, adresse, codePostal, ville, telephone);
        this.nom = nom;
        this.prenom = prenom;
        this.adresse = adresse;
        this.codePostal = codePostal;
        this.ville = ville;
        this.telephone = telephone;
    }

    public void ajouterCompte(Compte compte) {
        verifierActif();
        Objects.requireNonNull(compte, "Le compte est obligatoire");
        if (!comptes.contains(compte)) {
            comptes.add(compte);
        }
    }

    public void cloturer() {
        verifierActif();
        this.statut = StatutClient.CLOTURE;
        this.dateCloture = LocalDateTime.now();
    }

    public boolean estActif() {
        return statut == StatutClient.ACTIF;
    }

    private void verifierActif() {
        if (!estActif()) {
            throw new ClientClotureException(id);
        }
    }

    private static void validerChamps(String nom, String prenom, String adresse,
                                      String codePostal, String ville, String telephone) {
        exigerNonVide(nom, "Le nom du client est obligatoire");
        exigerNonVide(prenom, "Le prénom du client est obligatoire");
        exigerNonVide(adresse, "L'adresse du client est obligatoire");
        exigerNonVide(codePostal, "Le code postal du client est obligatoire");
        exigerNonVide(ville, "La ville du client est obligatoire");
        exigerNonVide(telephone, "Le téléphone du client est obligatoire");
    }

    private static void exigerNonVide(String valeur, String message) {
        if (valeur == null || valeur.isBlank()) {
            throw new IllegalArgumentException(message);
        }
    }

    public UUID getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public String getAdresse() {
        return adresse;
    }

    public String getCodePostal() {
        return codePostal;
    }

    public String getVille() {
        return ville;
    }

    public String getTelephone() {
        return telephone;
    }

    public StatutClient getStatut() {
        return statut;
    }

    public LocalDateTime getDateCloture() {
        return dateCloture;
    }

    public List<Compte> getComptes() {
        return List.copyOf(comptes);
    }
}
