// Modification : Nathan — 2026-12-18 11:23 — création du compte courant (découvert 1000 € par défaut)
// Modification : Nathan — 2026-12-18 11:30 — clôture logique (statut, date de clôture, cartes dans restore)
// Modification : Nathan — 2026-12-18 11:35 — statut ACTIF et date de clôture en LocalDateTime (skill banquier-expert)
package com.proxibanque.si.domain.compte;

import com.proxibanque.si.domain.carte.CarteBancaire;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

// Compte courant : peut passer en négatif jusqu'au découvert autorisé
public class CompteCourant extends Compte {

    // valeur du sujet
    public static final BigDecimal DECOUVERT_PAR_DEFAUT = new BigDecimal("1000");

    private BigDecimal autorisationDecouvert;

    private CompteCourant(String numeroCompte, UUID clientId, BigDecimal solde, LocalDate dateOuverture,
                          StatutCompte statut, LocalDateTime dateCloture, BigDecimal autorisationDecouvert) {
        super(numeroCompte, clientId, solde, dateOuverture, statut, dateCloture);
        this.autorisationDecouvert = autorisationDecouvert;
    }

    public static CompteCourant ouvrir(String numeroCompte, UUID clientId) {
        return new CompteCourant(numeroCompte, clientId, BigDecimal.ZERO, LocalDate.now(),
                StatutCompte.ACTIF, null, DECOUVERT_PAR_DEFAUT);
    }

    // utilisé par l'adaptateur JPA pour recréer un compte existant
    public static CompteCourant restore(String numeroCompte, UUID clientId, BigDecimal solde, LocalDate dateOuverture,
                                        StatutCompte statut, LocalDateTime dateCloture,
                                        BigDecimal autorisationDecouvert, List<CarteBancaire> cartes) {
        CompteCourant compte = new CompteCourant(numeroCompte, clientId, solde, dateOuverture,
                statut, dateCloture, autorisationDecouvert);
        compte.restaurerCartes(cartes);
        return compte;
    }

    @Override
    public void debiter(BigDecimal montant) {
        verifierActif();
        verifierMontantPositif(montant);

        BigDecimal nouveauSolde = solde.subtract(montant);
        // ex : avec 1000 de découvert, le solde ne doit pas passer sous -1000
        if (nouveauSolde.compareTo(autorisationDecouvert.negate()) < 0) {
            throw new SoldeInsuffisantException(getNumeroCompte(), montant);
        }
        solde = nouveauSolde;
    }

    public void modifierDecouvert(BigDecimal nouveauDecouvert) {
        verifierActif();
        // 0 est accepté (= plus de découvert), pas une valeur négative
        if (nouveauDecouvert == null || nouveauDecouvert.signum() < 0) {
            throw new MontantInvalideException(nouveauDecouvert);
        }
        autorisationDecouvert = nouveauDecouvert;
    }

    public BigDecimal getAutorisationDecouvert() {
        return autorisationDecouvert;
    }
}
