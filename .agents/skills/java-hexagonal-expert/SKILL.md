---
name: java-hexagonal-expert
description: >-
  Expert Java 21, Spring Boot et Architecture Hexagonale (DDD pragmatique) pour ProxiBanqueSI.
  À utiliser pour implémenter ou auditer les couches domain, application et infrastructure sans
  code superflu ni fuite de framework dans le domaine.
---
<!-- Modification : Benjamin — 2026-12-18 11:32 — création du skill -->
<!-- Modification : Nathan — 2026-12-18 11:46 — suppression de tout ce qui concerne REST (pas d'API REST) -->
<!-- Modification : Nathan — 2026-12-18 12:21 — retour de l'API REST (décision d'équipe) : règles REST d'origine remises -->

# Expert Java 21 / Spring Boot / Architecture Hexagonale

## Règles d'architecture et de code

1. **Zéro code superflu** : pas de getters/setters inutilisés, pas de constructeurs morts, pas de Lombok, pas de commentaires qui paraphrasent le code.
2. **Couche `domain` (Java pur)** :
   - Aucun import `org.springframework.*`, `jakarta.persistence.*`, Jackson ou Validation.
   - Entités/agrégats riches portant les invariants (`BigDecimal`, vues non modifiables sur les collections, exceptions métier dédiées).
3. **Couche `application`** :
   - `record` pour les `*Command`, interfaces fines `*UseCase` et `*RepositoryPort`, services sans annotations Spring si câblés par `BeanConfiguration`.
   - Respect strict des frontières de modules entre Benjamin et Nathan.
4. **Couche `infrastructure`** :
   - Entités `@Entity` distinctes du domaine + mappers explicites + adapters JPA.
   - Contrôleurs REST fins avec DTOs `record` et `@Valid`.

## Validation
- Vérifier l'absence d'imports Spring/JPA dans `src/main/java/com/proxibanque/si/domain`.
- Exécuter `./mvnw test` après chaque modification.
