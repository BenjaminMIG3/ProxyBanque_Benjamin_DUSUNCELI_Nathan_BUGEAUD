<!-- Modification : Benjamin — 2026-12-18 10:45 — création de la TODO list -->
<!-- Modification : Nathan — 2026-12-18 11:42 — étapes 0, 1 et 2 de Nathan cochées, tâches REST abandonnées -->
<!-- Modification : Benjamin — 2026-12-18 11:42 — validation Phase 1 et Phase 2 Benjamin -->
# TODO List — ProxiBanqueSI (Backend uniquement)

Répartition des tâches entre **Benjamin** et **Nathan** pour le backend **ProxiBanqueSI** en **Java 21 / Spring Boot / JPA-Hibernate**, selon l'architecture décrite dans [`docs/uml/README.md`](docs/uml/README.md).

> **Périmètre** : Backend d'**une agence unique** (API REST, logique métier, persistance JPA, tests).
> **Hors périmètre** : Frontend, réseau multi-agences, gestion de patrimoine et placements boursiers.

Les deux développeurs avancent sur des **features distinctes**. Un port publié par l'un est consommé par l'autre uniquement via son contrat, sans modifier le code de l'autre feature.

---

## Vue d'ensemble de la répartition

| Domaine de responsabilité | Benjamin — Agence, Clients, Audit | Nathan — Comptes, Cartes, Virements, Crédits |
| :--- | :--- | :--- |
| **Socle & Config** | Init Spring Boot, packages hexagonaux, `application.yml`, `BeanConfiguration` | `GlobalExceptionHandler`, OpenAPI / Swagger |
| **Domaine** | `Agence`, `Gerant`, `Conseiller`, `Client`, `RapportAudit`, `AnomalieAudit` | `Compte`, `CompteCourant`, `CompteEpargne`, `CarteBancaire`, `TypeCarte`, `StatutCarte`, `SimulationCredit`, `TypeCredit` |
| **Application** | `GererClientUseCase`, `AuditerAgenceUseCase`, `ClientService`, `AuditService` | `GererCompteUseCase`, `EffectuerVirementUseCase`, `SimulerCreditUseCase`, `CompteService`, `VirementService`, `CreditService` |
| **Ports publiés** | `AgenceRepositoryPort`, `ClientRepositoryPort` | `CompteRepositoryPort`, `CarteRepositoryPort` |
| **Persistance** | `Agence`, `Gerant`, `Conseiller`, `Client` | `Compte`, `CompteCourant`, `CompteEpargne`, `CarteBancaire` |
| **API REST** | `ClientController`, `AuditController` | `CompteController`, `VirementController`, `CreditController` |
| **Données de démo** | Seed de l'agence, du gérant, des conseillers et des clients | Seed des comptes et des cartes, après les clients |
| **Tests** | Unitaires et intégration de ses modules | Unitaires et intégration de ses modules |

### Contrats croisés (lecture seule)

| Consommateur | Port | Propriétaire | Usage autorisé |
| :--- | :--- | :--- | :--- |
| `ClientService` | `CompteRepositoryPort`, `CarteRepositoryPort` | Nathan | Suppression client : lister les comptes, désactiver les cartes, supprimer les comptes |
| `AuditService` | `CompteRepositoryPort` | Nathan | Lire les comptes d'un client pour l'audit |
| `CompteService` | `ClientRepositoryPort` | Benjamin | Vérifier que le client existe avant d'ouvrir un compte |

---

## Phase 0 — Initialisation & Socle technique

### Benjamin
- [x] Initialiser le projet Spring Boot (Java 21, Maven) avec `spring-boot-starter-webmvc`, `spring-boot-starter-data-jpa`, `spring-boot-starter-validation`, H2/PostgreSQL, JUnit 5 / Mockito.
- [x] Créer l'arborescence hexagonale (`domain`, `application`, `infrastructure`) et les sous-packages de feature (`agence`, `client`, `audit` / `compte`, `carte`, `virement`, `credit`).
- [x] Configurer `application.yml` (datasource, JPA/Hibernate, profils `dev`/`test`) et `BeanConfiguration` pour injecter les services sans annoter le domaine avec Spring.

### Nathan
- [ ] ~~Mettre en place `GlobalExceptionHandler` (`@RestControllerAdvice`) vers les codes HTTP `400`, `404`, `409`, `422`.~~ — abandonné : pas de REST
- [ ] ~~Configurer Springdoc OpenAPI / Swagger UI.~~ — abandonné : pas de REST

### Données de démo (après les entités JPA)
- [ ] **Benjamin** : `AgenceDataSeeder` (profil `dev`) pour l'agence unique, le gérant, les conseillers et les clients.
- [ ] **Nathan** : `CompteDataSeeder` (profil `dev`) pour les comptes et les cartes des clients déjà seedés.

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
  - Création d'un client avec contrôle de capacité du conseiller (max 10) via `AgenceRepositoryPort`.
  - Consultation et modification.
  - Suppression (clôture logique) : lister les comptes (`CompteRepositoryPort.findByClientId`), désactiver les cartes (`CarteRepositoryPort`), clôturer les comptes puis le client.
- [x] Implémenter `AuditService` : charger l'agence unique, parcourir ses clients et leurs comptes, signaler un découvert au-delà de **5 000 €** ou **50 000 €**.
- [x] Écrire les tests unitaires de `ClientService` et `AuditService` (mocks des ports, y compris ceux de Nathan).

### Nathan
- [x] Définir `GererCompteUseCase` (`AssocierCarteCommand`), `EffectuerVirementUseCase` (`VirementCommand`) et `SimulerCreditUseCase` (`SimulationCreditCommand`).
- [x] Définir et publier `CompteRepositoryPort` (`save`, `findByNumero`, `findByClientId`, `deleteAllByClientId`) et `CarteRepositoryPort` (`save`, `saveAll`, `findByNumeroCompte`, `findByClientId`). — `deleteAllByClientId` retiré : pas de suppression physique, on fait `compte.cloturer()` puis `save`.
- [ ] Implémenter `CompteService` : ouverture compte courant / épargne (client vérifié via `ClientRepositoryPort`), liste des comptes, modification du découvert, association d'une carte à un compte. — **fait sauf** la vérification du client, en attente du `ClientRepositoryPort` de Benjamin.
- [x] Implémenter `VirementService` : charger les comptes, débiter / créditer, persister, rollback si `SoldeInsuffisantException`.
- [x] Implémenter `CreditService` : valider les paramètres et calculer la simulation (19 % / 4 %).
- [x] Écrire les tests unitaires de `CompteService`, `VirementService` et `CreditService`.

---

## Phase 3 — Persistance JPA

### Benjamin
- [ ] Créer `AgenceEntity`, `GerantEntity`, `ConseillerEntity`, `ClientEntity`.
- [ ] Créer `SpringDataAgenceRepository`, `SpringDataConseillerRepository`, `SpringDataClientRepository`.
- [ ] Implémenter les mappers et `JpaAgenceAdapter`, `JpaClientAdapter`.
- [ ] Écrire les `@DataJpaTest` de ses adapters.

### Nathan
- [ ] Créer `CompteEntity` (héritage `SINGLE_TABLE` ou `JOINED`), `CompteCourantEntity`, `CompteEpargneEntity`, `CarteBancaireEntity` avec relation obligatoire vers un compte.
- [ ] Créer `SpringDataCompteRepository` et `SpringDataCarteRepository`.
- [ ] Implémenter les mappers et `JpaCompteAdapter`, `JpaCarteAdapter`.
- [ ] Écrire les `@DataJpaTest` de ses adapters.

---

## Phase 4 — API REST

### Benjamin
- [ ] DTOs / mappers REST clients et audit (`@Valid`).
- [ ] `ClientController` : `POST /api/clients`, `GET /api/clients/{id}`, `PUT /api/clients/{id}`, `DELETE /api/clients/{id}`.
- [ ] `AuditController` : `GET /api/audit`.
- [ ] Tests `MockMvc` de `ClientController` et `AuditController`.

### Nathan
- [ ] ~~DTOs / mappers REST comptes, cartes, virements et crédits (`@Valid`).~~ — abandonné : pas de REST
- [ ] ~~`CompteController` :~~ — abandonné : pas de REST
  - `POST /api/clients/{clientId}/comptes/courant`
  - `POST /api/clients/{clientId}/comptes/epargne`
  - `GET /api/clients/{clientId}/comptes`
  - `PATCH /api/comptes/{numero}/decouvert`
  - `POST /api/comptes/{numero}/cartes`
- [ ] ~~`VirementController` : `POST /api/virements`.~~ — abandonné : pas de REST
- [ ] ~~`CreditController` : `POST /api/credits/simulation`.~~ — abandonné : pas de REST
- [ ] Tests `MockMvc` de `CompteController`, `VirementController` et `CreditController`.

---

## Phase 5 — Finalisation & Recette (binôme)

- [ ] Vérifier l'architecture hexagonale (aucun import Spring/JPA dans `domain`).
- [ ] Lancer toute la suite de tests et contrôler la couverture.
- [ ] Recetter dans Swagger : création client, ouverture de compte, association de carte, virement, suppression client, simulation crédit, `GET /api/audit`.
- [ ] Vérifier que [`README.md`](README.md) décrit toujours les commandes de lancement et les endpoints réellement disponibles.
