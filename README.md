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
- API REST + OpenAPI / Swagger UI
- Tests JUnit 5 / Mockito / MockMvc

## Documentation

- Répartition des tâches : [TODO_LIST.md](TODO_LIST.md)
- Diagrammes UML : [docs/uml/README.md](docs/uml/README.md)
- Sujet d'origine : [docs/sujet/Proxibanque-v1-PROJET-UML-JAVA-JSE0-1.pdf](docs/sujet/Proxibanque-v1-PROJET-UML-JAVA-JSE0-1.pdf)

## État actuel

Le socle Maven / Spring Boot est en place (Java 21, JUnit 5, packages hexagonaux). L'implémentation métier suit le [TODO_LIST.md](TODO_LIST.md).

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

Console H2 (profil `dev`) : `http://localhost:8080/h2-console`

## Endpoints prévus

| Méthode | Chemin | Responsable | Description |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/clients` | Benjamin | Créer un client |
| `GET` | `/api/clients/{id}` | Benjamin | Consulter un client |
| `PUT` | `/api/clients/{id}` | Benjamin | Modifier un client |
| `DELETE` | `/api/clients/{id}` | Benjamin | Supprimer un client, ses comptes et désactiver ses cartes |
| `GET` | `/api/audit` | Benjamin | Auditer les comptes de l'agence unique |
| `POST` | `/api/clients/{clientId}/comptes/courant` | Nathan | Ouvrir un compte courant |
| `POST` | `/api/clients/{clientId}/comptes/epargne` | Nathan | Ouvrir un compte épargne |
| `GET` | `/api/clients/{clientId}/comptes` | Nathan | Lister les comptes d'un client |
| `PATCH` | `/api/comptes/{numero}/decouvert` | Nathan | Modifier l'autorisation de découvert |
| `POST` | `/api/comptes/{numero}/cartes` | Nathan | Associer une carte à un compte |
| `POST` | `/api/virements` | Nathan | Effectuer un virement |
| `POST` | `/api/credits/simulation` | Nathan | Simuler un crédit |
