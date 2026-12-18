<!-- Modification : Nathan — 2026-12-18 12:28 — création : bilan de ce qui est implémenté et par qui -->
# Bilan d'implémentation — ProxiBanqueSI

Ce document liste ce qui est **réellement codé et testé** dans le dépôt, couche par couche, avec la personne qui l'a réalisé. L'auteur est celui de la première ligne de légende du fichier (`// Modification : … — création …`). La répartition prévue au départ est dans [TODO_LIST.md](../TODO_LIST.md).

- **Benjamin DUSUNCELI** : socle du projet, agence, conseillers, clients, audit.
- **Nathan BUGEAUD** : comptes, cartes, virements, crédits, API REST, test d'architecture, couverture.

## 1. Domaine (`domain`, Java pur)

Aucun import Spring, JPA, Jackson ni Validation : c'est vérifié automatiquement par `ArchitectureTest`.

| Élément | Ce qui est fait | Auteur |
| :--- | :--- | :--- |
| `Agence`, `Gerant` | Agence unique (id de 5 caractères alphanumériques, date de création, un gérant), ajout et recherche de conseillers | Benjamin |
| `Conseiller` | `assignerClient` avec **10 clients maximum** (`NombreMaxClientsAtteintException`) | Benjamin |
| `Client`, `StatutClient` | Coordonnées, modification, **clôture logique** (`ACTIF` / `CLOTURE` + date de clôture) | Benjamin |
| `RapportAudit`, `AnomalieAudit` | Rapport conforme, ou liste des comptes dont le découvert dépasse **5 000 €** ou **50 000 €** | Benjamin |
| `Compte` (abstrait) | `crediter`, `debiter`, `associerCarte`, **`cloturer`** (refusé si le solde n'est pas à 0, désactive les cartes) | Nathan |
| `CompteCourant` | Découvert autorisé **1 000 €** par défaut, modifiable, débit refusé au-delà | Nathan |
| `CompteEpargne` | Taux **3 %** par défaut, aucun découvert | Nathan |
| `CarteBancaire`, `TypeCarte`, `StatutCarte` | Visa Electron / Visa Premier, toujours rattachée à un compte, désactivable | Nathan |
| `SimulationCredit`, `TypeCredit` | Consommation **19 %**, immobilier **4 %**, mensualité et coût total (formule d'amortissement, arrondi au centime) | Nathan |
| Exceptions métier | `ClientNonTrouve`, `ClientCloture`, `AgenceNonTrouvee`, `NombreMaxClientsAtteint` | Benjamin |
| Exceptions métier | `SoldeInsuffisant`, `MontantInvalide`, `CompteNonTrouve`, `CompteDejaExistant`, `CompteCloture`, `CompteNonSolde`, `CarteNonTrouve` | Nathan |

## 2. Application (`application`)

Les services n'ont aucune annotation Spring : ils sont déclarés en `@Bean` dans `BeanConfiguration` (Benjamin) et `CompteBeanConfiguration` (Nathan).

| Port d'entrée | Service | Ce qui est fait | Auteur |
| :--- | :--- | :--- | :--- |
| `GererClientUseCase` | `ClientService` | Créer un client (contrôle des 10 clients, **compte courant ouvert d'office**), consulter, modifier, supprimer = clôture logique des comptes et du client, cartes désactivées | Benjamin |
| `AuditerAgenceUseCase` | `AuditService` | Parcourt les clients de l'agence et signale les découverts hors seuil | Benjamin |
| `GererCompteUseCase` | `CompteService` | Ouvrir un compte courant / épargne (client vérifié, un seul compte actif par type), lister, modifier le découvert, associer une carte | Nathan |
| `EffectuerVirementUseCase` | `VirementService` | Virement tout ou rien dans une transaction : refusé si même compte, compte inconnu, clôturé ou solde insuffisant | Nathan |
| `SimulerCreditUseCase` | `CreditService` | Délègue le calcul à `SimulationCredit` | Nathan |

| Port de sortie | Rôle | Auteur |
| :--- | :--- | :--- |
| `AgenceRepositoryPort`, `ClientRepositoryPort` | Lecture / sauvegarde de l'agence et des clients (pas de `delete`) | Benjamin |
| `CompteRepositoryPort`, `CarteRepositoryPort` | Lecture / sauvegarde des comptes et des cartes (pas de `delete`) | Nathan |
| `TransactionRunner` | Transaction sans dépendre de Spring dans `application` | Nathan |

`GenerateurNumero` (Nathan) génère les numéros de compte (11 chiffres, unicité vérifiée) et de carte (16 chiffres). Il est partagé par `CompteService` et `ClientService` : ce code existait avant en double dans les deux services.

## 3. Infrastructure (`infrastructure`)

### Persistance JPA

| Élément | Ce qui est fait | Auteur |
| :--- | :--- | :--- |
| `AgenceEntity`, `GerantEntity`, `ConseillerEntity`, `ClientEntity` + mappers + `JpaAgenceAdapter`, `JpaClientAdapter` | Entités séparées du domaine, mapping explicite | Benjamin |
| `CompteEntity` (héritage `SINGLE_TABLE`), `CompteCourantEntity`, `CompteEpargneEntity`, `CarteBancaireEntity` + mappers + `JpaCompteAdapter`, `JpaCarteAdapter` | Comptes et cartes, `@EntityGraph` contre le N+1, aucune suppression physique | Nathan |
| `SpringTransactionRunner` | Implémentation de `TransactionRunner` avec `TransactionTemplate` | Nathan |

### API REST (`infrastructure.rest`)

Contrôleurs fins : ils valident le JSON (`@Valid`) et appellent directement le port d'entrée. Tout le code REST a été écrit par **Nathan**, y compris les contrôleurs qui appellent les use cases de Benjamin.

| Méthode | URL | Use case | Réponse |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/clients` | Créer un client | `201` + `Location` |
| `GET` | `/api/clients/{id}` | Consulter un client | `200` |
| `PUT` | `/api/clients/{id}` | Modifier un client | `200` |
| `DELETE` | `/api/clients/{id}` | Supprimer (clôture logique) | `204` |
| `GET` | `/api/audit` | Auditer l'agence | `200` |
| `POST` | `/api/clients/{clientId}/comptes/courant` | Ouvrir un compte courant | `201` |
| `POST` | `/api/clients/{clientId}/comptes/epargne` | Ouvrir un compte épargne | `201` |
| `GET` | `/api/clients/{clientId}/comptes` | Lister les comptes | `200` |
| `PATCH` | `/api/comptes/{numero}/decouvert` | Modifier le découvert | `204` |
| `POST` | `/api/comptes/{numero}/cartes` | Associer une carte | `201` |
| `POST` | `/api/virements` | Effectuer un virement | `204` |
| `POST` | `/api/credits/simulation` | Simuler un crédit | `200` |

Les erreurs sont renvoyées en `ProblemDetail` (RFC 9457) par `GlobalExceptionHandler` :

| Code | Cas |
| :--- | :--- |
| `400` | Champ invalide (détail par champ dans `errors`), JSON illisible, identifiant mal formé, virement vers le même compte |
| `404` | Client, compte, carte ou agence introuvable |
| `409` | Compte courant ou épargne déjà ouvert pour ce client |
| `422` | Règle métier : solde insuffisant, montant invalide, compte ou client clôturé, compte non soldé à la clôture, 10 clients atteints |
| `500` | Erreur inattendue (journalisée, sans détail interne dans la réponse) |

Swagger UI : `/swagger-ui.html` (`OpenApiConfig`, Nathan).

### Configuration et données de démo

| Élément | Ce qui est fait | Auteur |
| :--- | :--- | :--- |
| `application.yml`, profils `dev` / `test`, OSIV désactivé | Socle Spring Boot, H2 en mémoire | Benjamin (console H2 remise par Nathan) |
| `AgenceDataSeeder` (`dev`) | Agence AG001, gérant, 2 conseillers, 4 clients | Benjamin |
| `CompteDataSeeder` (`dev`) | Comptes et cartes des clients seedés, dont un compte à **-6 000 €** pour montrer l'audit | Nathan |

## 4. Tests

**104 tests**, tous verts (`./mvnw test`). Couverture JaCoCo dans `target/site/jacoco/index.html`.

| Couche | Tests | Auteur |
| :--- | :--- | :--- |
| Domaine | `AgenceTest`, `ConseillerTest`, `ClientTest`, `RapportAuditTest` (10) | Benjamin |
| Domaine | `CompteCourantTest`, `CompteEpargneTest`, `CarteBancaireTest`, `SimulationCreditTest` (20) | Nathan |
| Application (Mockito) | `ClientServiceTest`, `AuditServiceTest` (8) | Benjamin |
| Application (Mockito) | `CompteServiceTest`, `VirementServiceTest`, `CreditServiceTest` (15) | Nathan |
| JPA (`@DataJpaTest`) | `JpaAgenceAdapterTest`, `JpaClientAdapterTest` (4) | Benjamin |
| JPA (`@DataJpaTest`) | `JpaCompteAdapterTest`, `JpaCarteAdapterTest`, `VirementIntegrationTest` (12) | Nathan |
| Seeders | `AgenceDataSeederTest` (2) | Benjamin |
| Seeders | `CompteDataSeederTest` (3) | Nathan |
| REST (`@WebMvcTest` + MockMvc) | `ClientControllerTest`, `AuditControllerTest`, `CompteControllerTest`, `VirementControllerTest`, `CreditControllerTest` (26) | Nathan |
| Architecture | `ArchitectureTest` (2) : aucun import de framework dans `domain` et `application` | Nathan |
| Recette (`@SpringBootTest`) | `ProxiBanqueRecetteIntegrationTest` (1) : création client → épargne → carte → virement → audit → crédit → clôture | Benjamin |
| Démarrage | `ProxiBanqueSiApplicationTests` (1) | Benjamin |

Les tests REST utilisent `@WebMvcTest` : seuls le contrôleur et `GlobalExceptionHandler` sont chargés, et le port d'entrée est remplacé par un mock. On teste donc uniquement l'adaptateur HTTP (URL, JSON, validation, codes d'erreur), sans base ni service. La logique métier est déjà couverte par les tests du domaine et de l'application.

## 5. Décisions prises en cours de projet

- **Pas de gestion de patrimoine** (clients > 500 000 €) : retirée du périmètre par l'enseignant.
- **Pas de distinction particulier / entreprise** pour l'audit : le client n'a pas de type. Un découvert au-delà de 50 000 € est signalé avec le seuil de 50 000 €, un découvert entre 5 000 € et 50 000 € avec celui de 5 000 €.
- **Valeurs par défaut** : découvert 1 000 €, taux épargne 3 %, un compte courant ouvert à la création du client.
- **Aucune suppression physique** (obligation de conservation, LCB-FT) : « supprimer » un client clôture ses comptes (seulement si leur solde est à 0) et désactive ses cartes. Tout reste en base.
- **API REST** : retirée un temps pour se concentrer sur le métier, puis remise une fois le backend terminé.
