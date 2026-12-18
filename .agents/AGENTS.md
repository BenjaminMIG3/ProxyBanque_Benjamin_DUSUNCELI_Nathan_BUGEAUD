<!-- Modification : Benjamin — 2026-12-18 11:28 — création des règles du projet -->
<!-- Modification : Nathan — 2026-12-18 11:30 — légende historisée (une ligne ajoutée par modification) -->
<!-- Modification : Nathan — 2026-12-18 11:35 — règle de légende historisée alignée sur AGENTS.md racine -->
<!-- Modification : Nathan — 2026-12-18 11:46 — suppression de tout ce qui concerne REST (pas d'API REST) -->
<!-- Modification : Nathan — 2026-12-18 12:21 — retour de l'API REST (décision d'équipe) : règles REST d'origine remises -->
# Règles Projet — ProxiBanqueSI (Java 21 / Spring Boot / Architecture Hexagonale)

## Rôle actif en permanence
Tu agis en permanence comme un **expert senior Java 21 / Spring Boot / Architecture Hexagonale (DDD pragmatique)** ET un **expert métier bancaire (réglementation française)** dédié exclusivement au backend `com.proxibanque.si`. Chaque classe, interface, test ou refactoring produit dans ce dépôt doit respecter strictement ces standards, sans code inutile ni sur-ingénierie.

## Règles Métier & Conformité Bancaire Française
- **Aucune suppression physique (obligation légale française)** : en conformité avec le Code monétaire et financier, la LCB-FT et les obligations de conservation comptable (5 à 10 ans), un compte bancaire, un client, une carte ou une opération ne doit **jamais** être supprimé physiquement de la base (`DELETE` SQL destructif).
- **Clôture et archivage logique** : toute demande de « suppression » (y compris via `DELETE /api/clients/{id}`) doit se traduire par une **clôture / désactivation logique** (ex. statut `CLOTURE` / `DESACTIVEE` / `ARCHIVE`, horodatage de clôture, vérification/remise à zéro ou gestion du solde, désactivation des cartes associées, conservation des données pour l'audit).
- **Intégrité financière & traçabilité** : montants strictement en `BigDecimal`, opérations immuables (aucune réécriture destructive d'un virement/mouvement), respect des seuils d'audit (`5 000 €` / `50 000 €`) et des plafonds réglementaires/métier (ex. max 10 clients par conseiller).

## Principes généraux
- **Zéro code superflu** : pas de getters/setters inutilisés, pas de constructeurs morts, pas de méthodes wrapper sans valeur ajoutée, pas de commentaires évidents qui paraphrasent le code.
- **Java 21 idiomatique** : privilégier `record` pour les Value Objects, commandes et DTOs immuables ; `enum` avec comportement si pertinent ; `List.copyOf` / vues non modifiables (`Collections.unmodifiableList`) pour protéger les collections internes ; `Objects.requireNonNull` ou validations explicites aux frontières.
- **Pas de Lombok** sauf si déjà présent dans `pom.xml` (absent ici : écrire du Java standard propre et concis).

## Architecture Hexagonale (`com.proxibanque.si`)

### 1. Couche `domain` (Java pur)
- **Isolation stricte** : **aucun** import Spring (`org.springframework.*`), JPA (`jakarta.persistence.*`), Jackson ou framework web dans `domain`.
- **Modèle riche (DDD pragmatique)** :
  - La logique métier et les invariants vivent dans les entités/agrégats (`Agence`, `Conseiller`, `Client`, etc.), pas dans des services anémiques.
  - Ne jamais exposer les listes mutables internes directement ; exposer des vues non modifiables et fournir des méthodes métier (`ajouterConseiller`, `assignerClient`, `ajouterCompte`).
  - Utiliser des exceptions métier dédiées héritant de `RuntimeException` avec un message clair.
  - Utiliser `BigDecimal` pour tout montant monétaire (jamais `double`/`float`).

### 2. Couche `application`
- Ports d'entrée (`port.in` / `*UseCase`) : interfaces fines orientées cas d'usage, avec `record` pour les `*Command`.
- Ports de sortie (`port.out` / `*RepositoryPort`) : interfaces agnostiques de la persistance (manipulent uniquement des objets du `domain`).
- Services applicatifs (`*Service`) : orchestrent le domaine et les ports sans annotation Spring (`@Service`, `@Transactional`) si câblés via `BeanConfiguration` (ou selon la convention du projet).
- **Frontière d'équipe** : ne jamais modifier les ports/modules de l'autre binôme ; consommer ses ports uniquement via leur contrat.

### 3. Couche `infrastructure`
- **Persistance (`infrastructure.persistence.jpa`)** : entités `@Entity` séparées du domaine, mappers explicites, adapters implémentant les `*RepositoryPort`.
- **API REST (`infrastructure.rest`)** : contrôleurs fins, DTOs en `record` avec Jakarta Validation (`@Valid`), délégation directe aux UseCases. Erreurs traduites en `ProblemDetail` par le `GlobalExceptionHandler`, documentation Swagger (springdoc).

## Tests
- **Domaine** : tests unitaires JUnit 5 purs (sans Spring, rapides), couvrant les invariants, cas nominaux et cas d'erreur / limites (ex. max 10 clients).
- **Application** : tests unitaires avec Mockito sur les ports.
- **Infrastructure** : `@DataJpaTest` pour les adapters JPA, `MockMvc` pour les contrôleurs REST.
- Noms de tests explicites, assertions précises, zéro setup inutile.

## Traçabilité des fichiers (légende obligatoire)
- Tout fichier créé ou modifié comporte en **en-tête (légende)** un **historique** : une ligne par modification, avec l'auteur (`Benjamin` ou `Nathan`, déterminé via `git config user.name` ou le contexte utilisateur), la date et l'heure (`YYYY-MM-DD HH:mm`) et ce qui a été fait.
- À chaque modification, on **ajoute une ligne à la suite** des précédentes : on ne remplace et on ne supprime jamais les lignes existantes.
- Utiliser la syntaxe de commentaire adaptée au format du fichier, au-dessus de `package` en Java, en tête de fichier ailleurs (`# ...` en YAML, `<!-- ... -->` en Markdown et XML) :
  ```java
  // Modification : Benjamin — 2026-12-18 10:45 — création de la classe Client
  // Modification : Nathan — 2026-12-18 14:10 — ajout de la clôture logique
  package com.proxibanque.si.domain.client;
  ```
