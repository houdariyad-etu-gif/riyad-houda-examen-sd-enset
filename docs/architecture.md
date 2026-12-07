# Architecture technique

## Choix retenus pour le POC

- Java 21, Spring Boot 3.3.5 et Spring Cloud 2023.0.3.
- Axon Framework et Axon Server pour CQRS, Event Sourcing et la communication événementielle.
- Eureka pour l'enregistrement et la découverte des services.
- H2 pour conserver les projections de lecture des services métier.
- Angular pour l'interface web, qui communique avec le backend par l'API Gateway.
- Le chatbot utilise MCP pour interroger les données de lecture des services métier.

## Architecture des services

```mermaid
flowchart LR
    U[Client web ou mobile] --> FE[Frontend Angular]
    FE --> GW[API Gateway réactive]
    GW --> BS[Beneficiary Service]
    GW --> TS[Transfer Service]
    GW --> CS[Chatbot Service]

    CFG[Config Service] -. configuration .-> GW
    CFG -. configuration .-> BS
    CFG -. configuration .-> TS
    CFG -. configuration .-> CS
    REG[Discovery Service Eureka] -. découverte .-> GW
    REG -. découverte .-> BS
    REG -. découverte .-> TS
    REG -. découverte .-> CS

    BS <--> AX[Axon Server\nEvent Store et message broker]
    TS <--> AX
    BS --> BDB[(H2\nprojections bénéficiaires)]
    TS --> TDB[(H2\nprojections virements)]

    HOST[Client IA compatible MCP] <-->|MCP Streamable HTTP| CS
    CS -->|API de lecture| BS
    CS -->|API de lecture| TS
```

Les services métier séparent les opérations d'écriture (commandes et événements) des
consultations (projections de lecture). Les événements sont conservés dans Axon Server;
les projections H2 sont reconstruites à partir des événements. Le chatbot expose des
outils MCP en lecture seule qui interrogent les API de lecture des services métier.

L'interface Angular se trouve dans `frontend/`. Depuis ce dossier, `npm install` installe
les dépendances et `npm start` lance l'application sur `http://localhost:4200`. Le proxy
de développement transmet `/api` à l'API Gateway sur le port 8080.

## Lancement avec Docker Compose

Depuis la racine du dépôt, exécuter `docker compose up --build`. L'interface est disponible
sur `http://localhost:4200`, la gateway sur `http://localhost:8080` et Eureka sur
`http://localhost:8761`. Pour activer les réponses OpenAI, définir `OPENAI_API_KEY` dans
l'environnement avant de démarrer Compose; sans clé, le chatbot conserve ses réponses locales.

## Modèle de domaine global

```mermaid
classDiagram
    class Beneficiary {
        +UUID id
        +String nom
        +String prenom
        +String rib
        +PersonType typePersonne
    }

    class Transfer {
        +UUID id
        +UUID beneficiaryId
        +String sourceRib
        +BigDecimal montant
        +String description
        +Instant date
        +TransferType type
        +TransferStatus statut
    }

    class PersonType {
        <<enumeration>>
        PHYSICAL
        LEGAL
    }

    class TransferType {
        <<enumeration>>
        NORMAL
        INSTANTANEOUS
    }

    class TransferStatus {
        <<enumeration>>
        PENDING
        EXECUTED
        REJECTED
        CANCELED
    }

    Beneficiary "1" <-- "0..*" Transfer : beneficiaryId
    Beneficiary --> PersonType
    Transfer --> TransferType
    Transfer --> TransferStatus
```

Le bénéficiaire et le virement sont gérés par des services indépendants; le virement
référence le bénéficiaire par son identifiant, sans relation JPA entre les services.
