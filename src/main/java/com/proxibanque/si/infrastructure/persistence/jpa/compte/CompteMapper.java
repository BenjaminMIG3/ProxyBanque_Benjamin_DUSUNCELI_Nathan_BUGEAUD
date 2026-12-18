// Modification : Nathan — 2026-12-18 11:58 — création du mapper compte entité <-> domaine
package com.proxibanque.si.infrastructure.persistence.jpa.compte;

import com.proxibanque.si.domain.carte.CarteBancaire;
import com.proxibanque.si.domain.compte.Compte;
import com.proxibanque.si.domain.compte.CompteCourant;
import com.proxibanque.si.domain.compte.CompteEpargne;
import com.proxibanque.si.infrastructure.persistence.jpa.carte.CarteBancaireEntity;
import com.proxibanque.si.infrastructure.persistence.jpa.carte.CarteMapper;

import java.util.ArrayList;
import java.util.List;

public final class CompteMapper {

    private CompteMapper() {
    }

    public static Compte toDomain(CompteEntity entity) {
        List<CarteBancaire> cartes = new ArrayList<>();
        for (CarteBancaireEntity carte : entity.getCartes()) {
            cartes.add(CarteMapper.toDomain(carte));
        }

        if (entity instanceof CompteCourantEntity courant) {
            return CompteCourant.restore(courant.getNumeroCompte(), courant.getClientId(), courant.getSolde(),
                    courant.getDateOuverture(), courant.getStatut(), courant.getDateCloture(),
                    courant.getAutorisationDecouvert(), cartes);
        }
        if (entity instanceof CompteEpargneEntity epargne) {
            return CompteEpargne.restore(epargne.getNumeroCompte(), epargne.getClientId(), epargne.getSolde(),
                    epargne.getDateOuverture(), epargne.getStatut(), epargne.getDateCloture(),
                    epargne.getTauxRemuneration(), cartes);
        }
        throw new IllegalStateException("Type de compte inconnu : " + entity.getClass());
    }

    // nouvelle entité avec les champs qui ne changent jamais (numéro, client, date d'ouverture)
    public static CompteEntity toNouvelleEntity(Compte compte) {
        CompteEntity entity;
        if (compte instanceof CompteCourant) {
            entity = new CompteCourantEntity();
        } else if (compte instanceof CompteEpargne epargne) {
            CompteEpargneEntity epargneEntity = new CompteEpargneEntity();
            epargneEntity.setTauxRemuneration(epargne.getTauxRemuneration());
            entity = epargneEntity;
        } else {
            throw new IllegalStateException("Type de compte inconnu : " + compte.getClass());
        }
        entity.setNumeroCompte(compte.getNumeroCompte());
        entity.setClientId(compte.getClientId());
        entity.setDateOuverture(compte.getDateOuverture());
        return entity;
    }

    // recopie ce qui peut changer : solde, statut, découvert et cartes
    public static void mettreAJour(CompteEntity entity, Compte compte) {
        entity.setSolde(compte.getSolde());
        entity.setStatut(compte.getStatut());
        entity.setDateCloture(compte.getDateCloture());
        if (entity instanceof CompteCourantEntity courantEntity && compte instanceof CompteCourant courant) {
            courantEntity.setAutorisationDecouvert(courant.getAutorisationDecouvert());
        }

        // le domaine ne retire jamais de carte : on ajoute les nouvelles et on met à jour le statut des autres
        for (CarteBancaire carte : compte.getCartes()) {
            CarteBancaireEntity existante = chercherCarte(entity, carte.getNumeroCarte());
            if (existante == null) {
                entity.getCartes().add(CarteMapper.toEntity(carte, entity));
            } else {
                existante.setStatut(carte.getStatut());
            }
        }
    }

    private static CarteBancaireEntity chercherCarte(CompteEntity entity, String numeroCarte) {
        for (CarteBancaireEntity carte : entity.getCartes()) {
            if (carte.getNumeroCarte().equals(numeroCarte)) {
                return carte;
            }
        }
        return null;
    }
}
