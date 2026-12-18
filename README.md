<!-- Modification : Benjamin — 2026-12-18 10:45 — création du README -->
<!-- Modification : Nathan — 2026-12-18 11:46 — suppression de tout ce qui concerne REST (pas d'API REST) -->
<!-- Modification : Benjamin — 2026-12-18 12:14 — mise à jour état actuel du projet (Phase 4) -->
# ProxiBanqueSI

Backend de **ProxiBanqueSI**, système d'information de l'agence ProxiBanque.

Le périmètre retenu est **une seule agence**.

## Périmètre

**Inclus**

- Gestion des clients (création, consultation, modification, suppression)
- Comptes courant / épargne et cartes bancaires rattachées à un compte
- Virement compte à compte
- Simulation de crédit consommation (19 %) et immobilier (4 %)
- Audit des comptes de l'agence (découvert > 5 000 € ou > 50 000 €)

**Exclus**

- Frontend
- Réseau multi-agences
- Gestion de patrimoine et placements boursiers

## Stack

- Java 21
- Maven
- Spring Boot 4.2.1
- JPA / Hibernate
- Architecture hexagonale (`domain`, `application`, `infrastructure`)
- Tests JUnit 5 / Mockito

## Documentation

- Répartition des tâches : [TODO_LIST.md](TODO_LIST.md)
- Diagrammes UML : [docs/uml/README.md](docs/uml/README.md)
- Sujet d'origine : [docs/sujet/Proxibanque-v1-PROJET-UML-JAVA-JSE0-1.pdf](docs/sujet/Proxibanque-v1-PROJET-UML-JAVA-JSE0-1.pdf)

## État actuel

Le backend complet (domaine Java pur, services applicatifs, persistance JPA, seeders `dev` et tests unitaires/intégration) est implémenté conformément à [TODO_LIST.md](TODO_LIST.md).

## Prérequis

- JDK 21
- Maven 3.9+ (ou `./mvnw`)
- Base H2 en développement, ou PostgreSQL selon le profil choisi

## Lancement

```bash
./mvnw spring-boot:run
```

Tests :

```bash
./mvnw test
```

## Cas d'usage

Pas d'API REST : les cas d'usage sont appelés directement en Java via leurs ports d'entrée.

| Cas d'usage | Port d'entrée | Responsable |
| :--- | :--- | :--- |
| Créer, consulter, modifier un client | `GererClientUseCase` | Benjamin |
| Supprimer un client (clôture logique de ses comptes et désactivation de ses cartes) | `GererClientUseCase` | Benjamin |
| Auditer les comptes de l'agence unique | `AuditerAgenceUseCase` | Benjamin |
| Ouvrir un compte courant / épargne, lister les comptes | `GererCompteUseCase` | Nathan |
| Modifier l'autorisation de découvert, associer une carte | `GererCompteUseCase` | Nathan |
| Effectuer un virement | `EffectuerVirementUseCase` | Nathan |
| Simuler un crédit | `SimulerCreditUseCase` | Nathan |
