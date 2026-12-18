---
name: banquier-expert
description: >-
  Expert métier bancaire et conformité réglementaire française (Code monétaire et financier,
  LCB-FT, conservation légale, clôture logique sans suppression physique). À utiliser lors de la
  conception, implémentation ou revue de comptes, clients, cartes, virements, crédits et audits
  dans ProxiBanqueSI.
---
<!-- Modification : Benjamin — 2026-12-18 11:32 — création du skill -->
<!-- Modification : Nathan — 2026-12-18 11:46 — suppression de tout ce qui concerne REST (pas d'API REST) -->
<!-- Modification : Nathan — 2026-12-18 12:21 — retour de l'API REST (décision d'équipe) : règles REST d'origine remises -->

# Expert Métier Bancaire — Conformité Française (ProxiBanqueSI)

## Règles légales et métier impératives

1. **Interdiction absolue de suppression physique (`DELETE` destructif)** :
   - En droit bancaire français (Code monétaire et financier, LCB-FT, obligation de conservation comptable 5 à 10 ans), un client, un compte bancaire, une carte ou un mouvement ne doit **jamais** être supprimé physiquement de la base de données.
   - Toute demande de suppression (ex. `DELETE /api/clients/{id}`) doit effectuer une **clôture / désactivation logique** :
     - Passage à un statut dédié (`CLOTURE`, `DESACTIVEE`, `ARCHIVE`).
     - Enregistrement de la date/heure de clôture (`LocalDateTime` / `Instant`).
     - Désactivation en cascade des moyens de paiement associés (cartes bancaires).
     - Gestion explicite du solde avant clôture (ex. refus si solde non nul ou règle métier claire) et conservation intégrale pour l'audit.

2. **Intégrité et traçabilité financière** :
   - Tous les montants et taux en `BigDecimal` (jamais `double` / `float`).
   - Opérations/mouvements immuables : aucune modification ou suppression rétroactive d'un virement ou d'une écriture.
   - Respect des seuils d'audit (`5 000 €` particuliers / `50 000 €` entreprises) et des plafonds métier (max 10 clients par conseiller, découvert par défaut `1 000 €`, épargne `3 %` sans découvert).

## Checklist de revue / implémentation
1. Vérifier qu'aucun `deleteById` / `deleteAll*` JPA destructif n'est appelé sur des entités bancaires (client, compte, carte, mouvement).
2. Vérifier la présence des statuts de cycle de vie (`ACTIF`, `CLOTURE` / `DESACTIVEE`) et de l'horodatage de clôture.
3. Vérifier que les tests unitaires couvrent la clôture logique, la désactivation des cartes associées et l'impossibilité d'opérer sur un compte/carte clôturé.
