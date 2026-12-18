// Modification : Nathan — 2026-12-18 11:23 — création de la classe abstraite Compte (crediter, debiter, cartes)
// Modification : Nathan — 2026-12-18 11:30 — clôture logique (statut, cloturer) au lieu de la suppression, List.copyOf, requireNonNull
// Modification : Nathan — 2026-12-18 11:35 — statut ACTIF et clôture horodatée en LocalDateTime (skill banquier-expert)
package com.proxibanque.si.domain.compte;

import com.proxibanque.si.domain.carte.CarteBancaire;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

// Un compte n'est jamais supprimé (obligation légale) : on le clôture
public abstract class Compte {

    private final String numeroCompte;
    private final UUID clientId;
    private final LocalDate dateOuverture;
    protected BigDecimal solde;
    private StatutCompte statut;
    private LocalDateTime dateCloture;
    private final List<CarteBancaire> cartes = new ArrayList<>();

    protected Compte(String numeroCompte, UUID clientId, BigDecimal solde, LocalDate dateOuverture,
                     StatutCompte statut, LocalDateTime dateCloture) {
        this.numeroCompte = Objects.requireNonNull(numeroCompte);
        this.clientId = Objects.requireNonNull(clientId);
        this.solde = Objects.requireNonNull(solde);
        this.dateOuverture = Objects.requireNonNull(dateOuverture);
        this.statut = Objects.requireNonNull(statut);
        this.dateCloture = dateCloture;
    }

    public void crediter(BigDecimal montant) {
        verifierActif();
        verifierMontantPositif(montant);
        solde = solde.add(montant);
    }

    // la règle de débit dépend du type de compte (découvert ou non)
    public abstract void debiter(BigDecimal montant);

    public void associerCarte(CarteBancaire carte) {
        verifierActif();
        cartes.add(Objects.requireNonNull(carte));
    }

    // appelée quand le client est "supprimé" : les cartes sont désactivées et le compte archivé
    public void cloturer() {
        verifierActif();
        if (solde.signum() != 0) {
            throw new CompteNonSoldeException(numeroCompte, solde);
        }
        for (CarteBancaire carte : cartes) {
            carte.desactiver();
        }
        statut = StatutCompte.CLOTURE;
        dateCloture = LocalDateTime.now();
    }

    public boolean estActif() {
        return statut == StatutCompte.ACTIF;
    }

    // pour les reconstructions depuis la base, sans repasser par les règles
    protected void restaurerCartes(List<CarteBancaire> cartesEnBase) {
        cartes.addAll(cartesEnBase);
    }

    protected void verifierActif() {
        if (!estActif()) {
            throw new CompteClotureException(numeroCompte);
        }
    }

    protected void verifierMontantPositif(BigDecimal montant) {
        if (montant == null || montant.signum() <= 0) {
            throw new MontantInvalideException(montant);
        }
    }

    public String getNumeroCompte() {
        return numeroCompte;
    }

    public UUID getClientId() {
        return clientId;
    }

    public BigDecimal getSolde() {
        return solde;
    }

    public LocalDate getDateOuverture() {
        return dateOuverture;
    }

    public StatutCompte getStatut() {
        return statut;
    }

    public LocalDateTime getDateCloture() {
        return dateCloture;
    }

    public List<CarteBancaire> getCartes() {
        return List.copyOf(cartes);
    }
}
