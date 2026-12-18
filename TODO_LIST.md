<!-- Modification : Benjamin — 2026-12-18 10:45 — création de la TODO list -->
<!-- Modification : Nathan — 2026-12-18 11:42 — étapes 0, 1 et 2 de Nathan cochées, tâches REST abandonnées -->
<!-- Modification : Benjamin — 2026-12-18 11:42 — validation Phase 1 et Phase 2 Benjamin -->
<!-- Modification : Nathan — 2026-12-18 11:46 — suppression de tout ce qui concerne REST (pas d'API REST) -->
<!-- Modification : Nathan — 2026-12-18 11:50 — CompteService coché : vérification du client branchée -->
<!-- Modification : Benjamin — 2026-12-18 11:53 — précision ouverture compte courant par défaut à la création client -->
<!-- Modification : Nathan — 2026-12-18 12:00 — étape 3 de Nathan cochée (persistance JPA comptes et cartes) -->
<!-- Modification : Benjamin — 2026-12-18 12:04 — validation Phase 3 Persistance JPA Benjamin -->
<!-- Modification : Benjamin — 2026-12-18 12:07 — ajout AgenceDataSeeder (profil dev) -->
<!-- Modification : Nathan — 2026-12-18 12:10 — CompteDataSeeder coché -->
<!-- Modification : Nathan — 2026-12-18 12:13 — étape 4 (finalisation et recette) cochée -->
<!-- Modification : Benjamin — 2026-12-18 12:14 — validation Phase 4 Finalisation & Recette -->
<!-- Modification : Nathan — 2026-12-18 12:28 — phase 5 ajoutée et cochée (API REST, factorisation, documentation) -->
# TODO List — ProxiBanqueSI (Backend uniquement)

Répartition des tâches entre **Benjamin** et **Nathan** pour le backend **ProxiBanqueSI** en **Java 21 / Spring Boot / JPA-Hibernate**, selon l'architecture décrite dans [`docs/uml/README.md`](docs/uml/README.md).

> **Périmètre** : Backend d'**une agence unique** (logique métier, persistance JPA, API REST, tests).
> **Hors périmètre** : Frontend, réseau multi-agences, gestion de patrimoine et placements boursiers.

Les deux développeurs avancent sur des **features distinctes**. Un port publié par l'un est consommé par l'autre uniquement via son contrat, sans modifier le code de l'autre feature.

---

## Vue d'ensemble de la répartition

| Domaine de responsabilité | Benjamin — Agence, Clients, Audit | Nathan — Comptes, Cartes, Virements, Crédits |
| :--- | :--- | :--- |
| **Socle & Config** | Init Spring Boot, packages hexagonaux, `application.yml`, `BeanConfiguration` | — |
| **Domaine** | `Agence`, `Gerant`, `Conseiller`, `Client`, `RapportAudit`, `AnomalieAudit` | `Compte`, `CompteCourant`, `CompteEpargne`, `CarteBancaire`, `TypeCarte`, `StatutCarte`, `SimulationCredit`, `TypeCredit` |
| **Application** | `GererClientUseCase`, `AuditerAgenceUseCase`, `ClientService`, `AuditService` | `GererCompteUseCase`, `EffectuerVirementUseCase`, `SimulerCreditUseCase`, `CompteService`, `VirementService`, `CreditService` |
| **Ports publiés** | `AgenceRepositoryPort`, `ClientRepositoryPort` | `CompteRepositoryPort`, `CarteRepositoryPort` |
| **Persistance** | `Agence`, `Gerant`, `Conseiller`, `Client` | `Compte`, `CompteCourant`, `CompteEpargne`, `CarteBancaire` |
| **Données de démo** | Seed de l'agence, du gérant, des conseillers et des clients | Seed des comptes et des cartes, après les clients |
| **Tests** | Unitaires et intégration de ses modules | Unitaires et intégration de ses modules |

### Contrats croisés (lecture seule)

| Consommateur | Port | Propriétaire | Usage autorisé |
| :--- | :--- | :--- | :--- |
| `ClientService` | `CompteRepositoryPort`, `CarteRepositoryPort` | Nathan | Suppression client : lister les comptes, désactiver les cartes, clôturer les comptes |
| `AuditService` | `CompteRepositoryPort` | Nathan | Lire les comptes d'un client pour l'audit |
| `CompteService` | `ClientRepositoryPort` | Benjamin | Vérifier que le client existe avant d'ouvrir un compte |

---

## Phase 0 — Initialisation & Socle technique

### Benjamin
- [x] Initialiser le projet Spring Boot (Java 21, Maven) avec `spring-boot-starter-data-jpa`, `spring-boot-starter-validation`, H2/PostgreSQL, JUnit 5 / Mockito.
- [x] Créer l'arborescence hexagonale (`domain`, `application`, `infrastructure`) et les sous-packages de feature (`agence`, `client`, `audit` / `compte`, `carte`, `virement`, `credit`).
- [x] Configurer `application.yml` (datasource, JPA/Hibernate, profils `dev`/`test`) et `BeanConfiguration` pour injecter les services sans annoter le domaine avec Spring.

### Nathan

### Données de démo (après les entités JPA)
- [x] **Benjamin** : `AgenceDataSeeder` (profil `dev`) pour l'agence unique, le gérant, les conseillers et les clients.
- [x] **Nathan** : `CompteDataSeeder` (profil `dev`) pour les comptes et les cartes des clients déjà seedés (un client à -6 000 € pour la démo de l'audit).

---

## Phase 1 — Couche Domaine (Java pur)

### Benjamin
- [x] Implémenter `Agence` (id 5 caractères alphanumériques, `dateCreation`, un `Gerant`, `ajouterConseiller`).
- [x] Implémenter `Gerant` (`id`, `nom`, `prenom`).
- [x] Implémenter `Conseiller` (`id`, `nom`, `prenom`, `peutAjouterClient()`, `assignerClient()` avec **max 10 clients**).
- [x] Implémenter `Client` (`id`, `nom`, `prenom`, `adresse`, `codePostal`, `ville`, `telephone`, `ajouterCompte()`).
- [x] Implémenter `RapportAudit` et `AnomalieAudit`.
- [x] Créer les exceptions `NombreMaxClientsAtteintException`, `ClientNonTrouveException`, `AgenceNonTrouveeException`.
- [x] Écrire les tests unitaires `AgenceTest`, `ConseillerTest`, `ClientTest`, `RapportAuditTest`.

### Nathan
- [x] Implémenter la classe abstraite `Compte` (`numeroCompte`, `solde`, `dateOuverture`, `crediter()`, `debiter()`, `desactiverCartes()`). — `desactiverCartes()` remplacé par `cloturer()` (clôture logique, statut `ACTIF` / `CLOTURE`).
- [x] Implémenter `CompteCourant` (découvert par défaut **1 000 €**, `debiter()`, `modifierDecouvert()`).
- [x] Implémenter `CompteEpargne` (taux par défaut **3 %**, `debiter()` sans découvert).
- [x] Implémenter `TypeCarte` (`VISA_ELECTRON`, `VISA_PREMIER`), `StatutCarte` (`ACTIVE`, `DESACTIVEE`) et `CarteBancaire` rattachée à un `Compte` (`numeroCarte`, `typeCarte`, `statut`, `desactiver()`).
- [x] Implémenter `TypeCredit` (`CONSOMMATION` **19 %**, `IMMOBILIER` **4 %**) et `SimulationCredit` (mensualité et coût total).
- [x] Créer les exceptions `SoldeInsuffisantException`, `CompteNonTrouveException`, `MontantInvalideException`, `CarteNonTrouveException`. Ajout de `CompteDejaExistantException`, `CompteClotureException`, `CompteNonSoldeException`.
- [x] Écrire les tests unitaires `CompteCourantTest`, `CompteEpargneTest`, `CarteBancaireTest`, `SimulationCreditTest`.

---

## Phase 2 — Couche Application (Ports & Services)

### Benjamin
- [x] Définir `GererClientUseCase` (`CreerClientCommand`, `ModifierClientCommand`) et `AuditerAgenceUseCase`.
- [x] Définir et publier `AgenceRepositoryPort` (`findAgence()`, `save`) et `ClientRepositoryPort` (`save`, `findById`, `findAll` — clôture logique sans `deleteById`).
- [x] Implémenter `ClientService` :
  - Création d'un client avec contrôle de capacité du conseiller (max 10) via `AgenceRepositoryPort` et ouverture d'un compte courant par défaut (compte épargne à la demande).
  - Consultation et modification.
  - Suppression (clôture logique) : lister les comptes (`CompteRepositoryPort.findByClientId`), désactiver les cartes (`CarteRepositoryPort`), clôturer les comptes puis le client.
- [x] Implémenter `AuditService` : charger l'agence unique, parcourir ses clients et leurs comptes, signaler un découvert au-delà de **5 000 €** ou **50 000 €**.
- [x] Écrire les tests unitaires de `ClientService` et `AuditService` (mocks des ports, y compris ceux de Nathan).

### Nathan
- [x] Définir `GererCompteUseCase` (`AssocierCarteCommand`), `EffectuerVirementUseCase` (`VirementCommand`) et `SimulerCreditUseCase` (`SimulationCreditCommand`).
- [x] Définir et publier `CompteRepositoryPort` (`save`, `findByNumero`, `findByClientId`, `deleteAllByClientId`) et `CarteRepositoryPort` (`save`, `saveAll`, `findByNumeroCompte`, `findByClientId`). — `deleteAllByClientId` retiré : pas de suppression physique, on fait `compte.cloturer()` puis `save`.
- [x] Implémenter `CompteService` : ouverture compte courant / épargne (client vérifié via `ClientRepositoryPort`), liste des comptes, modification du découvert, association d'une carte à un compte.
- [x] Implémenter `VirementService` : charger les comptes, débiter / créditer, persister, rollback si `SoldeInsuffisantException`.
- [x] Implémenter `CreditService` : valider les paramètres et calculer la simulation (19 % / 4 %).
- [x] Écrire les tests unitaires de `CompteService`, `VirementService` et `CreditService`.

---

## Phase 3 — Persistance JPA

### Benjamin
- [x] Créer `AgenceEntity`, `GerantEntity`, `ConseillerEntity`, `ClientEntity`.
- [x] Créer `SpringDataAgenceRepository`, `SpringDataConseillerRepository`, `SpringDataClientRepository`.
- [x] Implémenter les mappers et `JpaAgenceAdapter`, `JpaClientAdapter` (+ déclaration des beans dans `BeanConfiguration`).
- [x] Écrire les `@DataJpaTest` de ses adapters.

### Nathan
- [x] Créer `CompteEntity` (héritage `SINGLE_TABLE` ou `JOINED`), `CompteCourantEntity`, `CompteEpargneEntity`, `CarteBancaireEntity` avec relation obligatoire vers un compte.
- [x] Créer `SpringDataCompteRepository` et `SpringDataCarteRepository`.
- [x] Implémenter les mappers et `JpaCompteAdapter`, `JpaCarteAdapter`. Plus `SpringTransactionRunner` et `CompteBeanConfiguration` (`CompteService` à déclarer quand `ClientRepositoryPort` aura son adapter).
- [x] Écrire les `@DataJpaTest` de ses adapters.

---

## Phase 4 — Finalisation & Recette (binôme)

- [x] Vérifier l'architecture hexagonale (aucun import Spring/JPA dans `domain`) : automatisé par `ArchitectureTest`.
- [x] Lancer toute la suite de tests et contrôler la couverture : JaCoCo, 98 % des lignes et 82 % des branches.
- [x] Recetter par des tests d'intégration : création client, ouverture de compte, association de carte, virement, suppression client, simulation crédit, audit : `ProxiBanqueRecetteIntegrationTest`.
- [x] Vérifier que [`README.md`](README.md) décrit toujours les commandes de lancement et les cas d'usage réellement disponibles.

---

## Phase 5 — API REST & documentation (réalisée par Nathan)

- [x] Factoriser la génération des numéros de compte et de carte dans `GenerateurNumero` (code en double dans `ClientService` et `CompteService`).
- [x] Remettre les dépendances Web MVC, springdoc et console H2, ainsi que les règles REST dans `AGENTS.md` et les skills.
- [x] `GlobalExceptionHandler` : erreurs en `ProblemDetail` (400 / 404 / 409 / 422 / 500) et détail des champs invalides.
- [x] `OpenApiConfig` : Swagger UI sur `/swagger-ui.html`.
- [x] `ClientController` et `AuditController` (use cases de Benjamin) : `POST/GET/PUT/DELETE /api/clients`, `GET /api/audit`.
- [x] `CompteController`, `VirementController`, `CreditController` : comptes, découvert, cartes, virement, simulation de crédit.
- [x] DTOs `record` validés par `@Valid`, tests MockMvc des 5 contrôleurs (26 tests, 104 au total).
- [x] Diagrammes UML mis à jour (contrôleurs, clôture logique), README complété et bilan [`docs/IMPLEMENTATION.md`](docs/IMPLEMENTATION.md).
