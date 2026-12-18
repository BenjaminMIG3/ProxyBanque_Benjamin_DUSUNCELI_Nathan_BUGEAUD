// Modification : Nathan — 2026-12-18 11:23 — création du compte épargne (taux 3 %, pas de découvert)
// Modification : Nathan — 2026-12-18 11:30 — clôture logique (statut, date de clôture, cartes dans restore)
// Modification : Nathan — 2026-12-18 11:35 — statut ACTIF et date de clôture en LocalDateTime (skill banquier-expert)
package com.proxibanque.si.domain.compte;

import com.proxibanque.si.domain.carte.CarteBancaire;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

// Compte épargne : jamais de solde négatif
public class CompteEpargne extends Compte {

    // valeur du sujet
    public static final BigDecimal TAUX_PAR_DEFAUT = new BigDecimal("0.03");

    private final BigDecimal tauxRemuneration;

    private CompteEpargne(String numeroCompte, UUID clientId, BigDecimal solde, LocalDate dateOuverture,
                          StatutCompte statut, LocalDateTime dateCloture, BigDecimal tauxRemuneration) {
        super(numeroCompte, clientId, solde, dateOuverture, statut, dateCloture);
        this.tauxRemuneration = tauxRemuneration;
    }

    public static CompteEpargne ouvrir(String numeroCompte, UUID clientId) {
        return new CompteEpargne(numeroCompte, clientId, BigDecimal.ZERO, LocalDate.now(),
                StatutCompte.ACTIF, null, TAUX_PAR_DEFAUT);
    }

    // utilisé par l'adaptateur JPA pour recréer un compte existant
    public static CompteEpargne restore(String numeroCompte, UUID clientId, BigDecimal solde, LocalDate dateOuverture,
                                        StatutCompte statut, LocalDateTime dateCloture,
                                        BigDecimal tauxRemuneration, List<CarteBancaire> cartes) {
        CompteEpargne compte = new CompteEpargne(numeroCompte, clientId, solde, dateOuverture,
                statut, dateCloture, tauxRemuneration);
        compte.restaurerCartes(cartes);
        return compte;
    }

    @Override
    public void debiter(BigDecimal montant) {
        verifierActif();
        verifierMontantPositif(montant);

        if (montant.compareTo(solde) > 0) {
            throw new SoldeInsuffisantException(getNumeroCompte(), montant);
        }
        solde = solde.subtract(montant);
    }

    public BigDecimal getTauxRemuneration() {
        return tauxRemuneration;
    }
}
