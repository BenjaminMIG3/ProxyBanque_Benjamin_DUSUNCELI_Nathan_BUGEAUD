<!-- Modification : Benjamin — 2026-12-18 10:45 — création du README -->
<!-- Modification : Nathan — 2026-12-18 11:46 — suppression de tout ce qui concerne REST (pas d'API REST) -->
<!-- Modification : Nathan — 2026-12-18 12:13 — état actuel, lancement sans serveur web, seeders et couverture -->
<!-- Modification : Benjamin — 2026-12-18 12:14 — mise à jour état actuel du projet (Phase 4) -->
<!-- Modification : Nathan — 2026-12-18 12:27 — README complété : architecture, lancement de l'API, endpoints, Swagger, erreurs, tests, répartition -->
# ProxiBanqueSI

Backend du système d'information de l'agence **ProxiBanque** : gestion des clients, comptes courant et épargne, cartes bancaires, virements, simulations de crédit et audit des comptes, exposés par une API REST.

Projet réalisé en binôme par **Benjamin DUSUNCELI** et **Nathan BUGEAUD**.

## Sommaire

- [Périmètre](#périmètre)
- [Stack](#stack)
- [Architecture](#architecture)
- [Lancer le projet](#lancer-le-projet)
- [API REST](#api-rest)
- [Règles métier](#règles-métier)
- [Tests](#tests)
- [Répartition du travail](#répartition-du-travail)
- [Documentation](#documentation)

## Périmètre

Une seule agence : un gérant, des conseillers, et au plus 10 clients par conseiller.

**Inclus**

- Clients : création, consultation, modification, suppression (clôture logique)
- Comptes courant / épargne, et cartes Visa Electron / Visa Premier rattachées à un compte
- Virement compte à compte
- Simulation de crédit consommation (19 %) et immobilier (4 %)
- Audit des comptes de l'agence (découvert au-delà de 5 000 € ou de 50 000 €)

**Exclus**

- Frontend
- Réseau multi-agences
- Gestion de patrimoine et placements boursiers (retirée du sujet par l'enseignant)

## Stack

| Outil | Version / usage |
| :--- | :--- |
| Java | 21 (records, pattern matching `instanceof`) |
| Spring Boot | 4.2.1 : Web MVC, Data JPA, Validation |
| Persistance | JPA / Hibernate, H2 en mémoire (PostgreSQL prévu dans le `pom`) |
| Documentation API | springdoc-openapi (Swagger UI) |
| Tests | JUnit 5, AssertJ, Mockito, `@DataJpaTest`, MockMvc |
| Couverture | JaCoCo |
| Build | Maven (`./mvnw`) |

## Architecture

Architecture **hexagonale** (ports et adaptateurs), en trois couches sous `com.proxibanque.si` :

```text
infrastructure ──► application ──► domain
 (REST, JPA,        (ports in/out,   (Java pur : entités,
  config Spring)     services)        règles métier)
```

| Couche | Contenu | Règle |
| :--- | :--- | :--- |
| `domain` | `Agence`, `Conseiller`, `Client`, `Compte`, `CompteCourant`, `CompteEpargne`, `CarteBancaire`, `SimulationCredit`, `RapportAudit`, exceptions métier | Java pur : aucun import Spring, JPA, Jackson ni Validation |
| `application` | Ports d'entrée (`*UseCase`, `*Command`), ports de sortie (`*RepositoryPort`, `TransactionRunner`), services (`*Service`) | Sans annotation Spring : les services sont déclarés en `@Bean` |
| `infrastructure.rest` | Contrôleurs, DTOs `record` validés par `@Valid`, `GlobalExceptionHandler` | Contrôleurs fins qui appellent directement un use case |
| `infrastructure.persistence` | Entités JPA séparées du domaine, mappers, adapters qui implémentent les ports de sortie | Aucune suppression physique |
| `infrastructure.config` | Beans des services, seeders de démo, Swagger | — |

`ArchitectureTest` fait échouer le build si `domain` ou `application` importe un framework.

## Lancer le projet

Prérequis : **JDK 21**. Maven est fourni par le wrapper `./mvnw`.

```bash
./mvnw spring-boot:run
```

L'application démarre sur `http://localhost:8080` avec le profil `dev` (par défaut) et une base H2 en mémoire, remplie au démarrage :

- `AgenceDataSeeder` : agence `AG001`, un gérant, 2 conseillers, 4 clients ;
- `CompteDataSeeder` : leurs comptes et cartes, dont un compte à **-6 000 €** qui fait remonter une anomalie à l'audit.

Pour changer de port (par exemple si 8080 est déjà pris) :

```bash
./mvnw spring-boot:run -Dspring-boot.run.arguments=--server.port=8090
```

| Outil | URL |
| :--- | :--- |
| Swagger UI | `http://localhost:8080/swagger-ui.html` |
| Description OpenAPI (JSON) | `http://localhost:8080/v3/api-docs` |
| Console H2 | `http://localhost:8080/h2-console` (JDBC URL `jdbc:h2:mem:proxibanque`, utilisateur `sa`, sans mot de passe) |

Les données sont en mémoire : elles repartent de zéro à chaque démarrage.

Les identifiants sont générés au démarrage. Pour créer un client, il faut l'id d'un conseiller : dans la console H2, `SELECT id, nom FROM conseiller;`. Les numéros de compte s'obtiennent avec `GET /api/clients/{id}/comptes` ou `SELECT numero_compte, solde FROM compte;`.

## API REST

| Méthode | URL | Action | Succès |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/clients` | Créer un client (compte courant ouvert d'office) | `201` |
| `GET` | `/api/clients/{id}` | Consulter un client | `200` |
| `PUT` | `/api/clients/{id}` | Modifier ses coordonnées | `200` |
| `DELETE` | `/api/clients/{id}` | Supprimer = clôturer le client et ses comptes, désactiver ses cartes | `204` |
| `GET` | `/api/audit` | Auditer l'agence | `200` |
| `POST` | `/api/clients/{clientId}/comptes/courant` | Ouvrir un compte courant | `201` |
| `POST` | `/api/clients/{clientId}/comptes/epargne` | Ouvrir un compte épargne | `201` |
| `GET` | `/api/clients/{clientId}/comptes` | Lister les comptes du client | `200` |
| `PATCH` | `/api/comptes/{numero}/decouvert` | Modifier le découvert autorisé | `204` |
| `POST` | `/api/comptes/{numero}/cartes` | Associer une carte | `201` |
| `POST` | `/api/virements` | Effectuer un virement | `204` |
| `POST` | `/api/credits/simulation` | Simuler un crédit | `200` |

Exemples :

```bash
# Simuler un crédit immobilier de 200 000 € sur 20 ans
curl -X POST localhost:8080/api/credits/simulation -H 'Content-Type: application/json' \
  -d '{"typeCredit":"IMMOBILIER","montant":200000,"dureeMois":240}'
# → {"typeCredit":"IMMOBILIER","montant":200000,"dureeMois":240,"tauxAnnuelFixe":0.04,"mensualite":1211.96,"coutTotal":90870.40}

# Auditer l'agence (le compte à -6 000 € du jeu de démo ressort)
curl localhost:8080/api/audit

# Virement entre deux comptes
curl -X POST localhost:8080/api/virements -H 'Content-Type: application/json' \
  -d '{"numeroCompteSource":"<11 chiffres>","numeroCompteDestination":"<11 chiffres>","montant":250}'
```

Les erreurs sont renvoyées au format `ProblemDetail` (RFC 9457) :

| Code | Quand |
| :--- | :--- |
| `400` | Champ invalide (détail par champ dans `errors`), JSON illisible, identifiant mal formé |
| `404` | Client, compte, carte ou agence introuvable |
| `409` | Le client a déjà un compte de ce type |
| `422` | Règle métier non respectée : solde insuffisant, compte ou client clôturé, compte non soldé, 10 clients atteints |
| `500` | Erreur inattendue (sans détail interne) |

## Règles métier

- **Aucune suppression physique** (Code monétaire et financier, LCB-FT, conservation 5 à 10 ans) : « supprimer » un client clôture ses comptes (refusé tant qu'un solde n'est pas à 0) et désactive ses cartes. Rien n'est effacé en base.
- **Montants en `BigDecimal`**, jamais en `double`.
- **10 clients maximum** par conseiller.
- **Un compte courant et un compte épargne actifs au plus** par client.
- **Compte courant** : découvert autorisé de 1 000 € par défaut, modifiable.
- **Compte épargne** : taux de 3 %, pas de découvert.
- **Virement** : tout ou rien, dans une transaction ; refusé vers le même compte, depuis ou vers un compte clôturé, ou si le solde (découvert compris) est insuffisant.
- **Crédit** : mensualité = M·t / (1 − (1 + t)^−n), avec t = taux annuel / 12, arrondie au centime.
- **Audit** : signale tout compte dont le découvert dépasse 5 000 € ou 50 000 €.

## Tests

```bash
./mvnw test
```

**104 tests** : domaine (JUnit pur), services (Mockito sur les ports), adapters JPA (`@DataJpaTest`), contrôleurs (`@WebMvcTest` + MockMvc), test d'architecture et recette de bout en bout (`ProxiBanqueRecetteIntegrationTest`).

Rapport de couverture JaCoCo généré par la même commande : `target/site/jacoco/index.html`.

## Répartition du travail

| | Benjamin DUSUNCELI | Nathan BUGEAUD |
| :--- | :--- | :--- |
| Socle | Projet Maven / Spring Boot, packages, `application.yml`, UML | JaCoCo, test d'architecture |
| Domaine | Agence, gérant, conseillers, clients, audit | Comptes, cartes, crédits |
| Application | `ClientService`, `AuditService` | `CompteService`, `VirementService`, `CreditService`, `TransactionRunner`, `GenerateurNumero` |
| Persistance | Agence, conseillers, clients | Comptes, cartes |
| Données de démo | `AgenceDataSeeder` | `CompteDataSeeder` |
| API REST | — | Les 5 contrôleurs, `GlobalExceptionHandler`, Swagger |
| Recette | `ProxiBanqueRecetteIntegrationTest` | — |

Le détail fichier par fichier est dans [docs/IMPLEMENTATION.md](docs/IMPLEMENTATION.md).

## Documentation

- Bilan de ce qui est implémenté, et par qui : [docs/IMPLEMENTATION.md](docs/IMPLEMENTATION.md)
- Avancement par phase : [TODO_LIST.md](TODO_LIST.md)
- Diagrammes UML (Mermaid) : [docs/uml/README.md](docs/uml/README.md)
- Règles du projet : [AGENTS.md](AGENTS.md)
- Sujet d'origine : [docs/sujet/Proxibanque-v1-PROJET-UML-JAVA-JSE0-1.pdf](docs/sujet/Proxibanque-v1-PROJET-UML-JAVA-JSE0-1.pdf)
