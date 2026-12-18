# Documentation UML — ProxiBanqueSI

Diagrammes Mermaid (`.mmd`) de **ProxiBanqueSI** : architecture hexagonale, Java 21 / Spring Boot / JPA-Hibernate, **agence unique**.

## Conventions

- Une seule `Agence` (id 5 caractères alphanumériques, `dateCreation`, un `Gerant`, des `Conseiller`).
- Un `Client` : `nom`, `prenom`, `adresse`, `codePostal`, `ville`, `telephone`.
- Un client peut avoir au plus un `CompteCourant` et un `CompteEpargne`.
- Une `CarteBancaire` est toujours rattachée à un `Compte`.
- Audit : compte débiteur de plus de 5 000 € ou de plus de 50 000 €.
- Crédit : consommation 19 %, immobilier 4 %.

## Diagrammes

- [use-cases.mmd](use-cases.mmd) : cas d'utilisation (Conseiller, Gérant / Auditeur).
- [domain-classes.mmd](domain-classes.mmd) : modèle du domaine en Java pur.
- [hexagonal-ports.mmd](hexagonal-ports.mmd) : adaptateurs REST, ports d'entrée, services, ports de sortie, adaptateurs JPA.
- [seq-virement.mmd](seq-virement.mmd) : virement compte à compte.
- [seq-suppression-client.mmd](seq-suppression-client.mmd) : suppression d'un client (désactivation des cartes du compte + suppression des comptes).
- [seq-audit.mmd](seq-audit.mmd) : audit de l'agence unique (`AuditerAgenceUseCase`).

## Noms applicatifs

| Cas d'usage | Port d'entrée | Service | Adaptateur REST |
| :--- | :--- | :--- | :--- |
| Gérer les clients | `GererClientUseCase` | `ClientService` | `ClientController` |
| Auditer l'agence | `AuditerAgenceUseCase` | `AuditService` | `AuditController` |
| Gérer comptes et cartes | `GererCompteUseCase` | `CompteService` | `CompteController` |
| Effectuer un virement | `EffectuerVirementUseCase` | `VirementService` | `VirementController` |
| Simuler un crédit | `SimulerCreditUseCase` | `CreditService` | `CreditController` |

## Prévisualisation dans le terminal

```bash
glow docs/uml/README.md
mermaid-ascii -f docs/uml/use-cases.mmd
mmdc -i docs/uml/domain-classes.mmd -o /tmp/domain.png && kitty +kitten icat /tmp/domain.png
```
