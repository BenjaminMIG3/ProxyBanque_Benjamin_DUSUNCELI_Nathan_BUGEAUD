<!-- Modification : Benjamin — 2026-12-18 10:45 — création de la documentation UML -->
<!-- Modification : Nathan — 2026-12-18 11:46 — suppression de tout ce qui concerne REST (pas d'API REST) -->
<!-- Modification : Benjamin — 2026-12-18 11:53 — ajout règle compte courant par défaut à la création client -->
<!-- Modification : Nathan — 2026-12-18 12:26 — retour des contrôleurs REST et clôture logique dans les diagrammes -->
# Documentation UML — ProxiBanqueSI

Diagrammes Mermaid (`.mmd`) de **ProxiBanqueSI** : architecture hexagonale, Java 21 / Spring Boot / JPA-Hibernate, **agence unique**.

## Conventions

- Une seule `Agence` (id 5 caractères alphanumériques, `dateCreation`, un `Gerant`, des `Conseiller`).
- Un `Client` : `nom`, `prenom`, `adresse`, `codePostal`, `ville`, `telephone`.
- À la création d'un `Client`, un `CompteCourant` est ouvert par défaut (découvert `1 000 €`) ; le `CompteEpargne` est ouvert à la demande.
- Un client peut avoir au plus un `CompteCourant` et un `CompteEpargne`.
- Une `CarteBancaire` est toujours rattachée à un `Compte`.
- Audit : compte débiteur de plus de 5 000 € ou de plus de 50 000 €.
- Crédit : consommation 19 %, immobilier 4 %.

## Diagrammes

- [use-cases.mmd](use-cases.mmd) : cas d'utilisation (Conseiller, Gérant / Auditeur).
- [domain-classes.mmd](domain-classes.mmd) : modèle du domaine en Java pur.
- [hexagonal-ports.mmd](hexagonal-ports.mmd) : contrôleurs REST, ports d'entrée, services, ports de sortie, adaptateurs JPA.
- [seq-virement.mmd](seq-virement.mmd) : virement compte à compte.
- [seq-suppression-client.mmd](seq-suppression-client.mmd) : suppression d'un client (clôture logique : cartes désactivées, comptes et client clôturés).
- [seq-audit.mmd](seq-audit.mmd) : audit de l'agence unique (`AuditerAgenceUseCase`).

## Noms applicatifs

| Cas d'usage | Port d'entrée | Service |
| :--- | :--- | :--- |
| Gérer les clients | `GererClientUseCase` | `ClientService` |
| Auditer l'agence | `AuditerAgenceUseCase` | `AuditService` |
| Gérer comptes et cartes | `GererCompteUseCase` | `CompteService` |
| Effectuer un virement | `EffectuerVirementUseCase` | `VirementService` |
| Simuler un crédit | `SimulerCreditUseCase` | `CreditService` |

## Prévisualisation dans le terminal

```bash
glow docs/uml/README.md
mermaid-ascii -f docs/uml/use-cases.mmd
mmdc -i docs/uml/domain-classes.mmd -o /tmp/domain.png && kitty +kitten icat /tmp/domain.png
```
