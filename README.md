# EnsetBank — plateforme bancaire distribuée

Prototype académique de banque en ligne réalisé avec une architecture microservices. Le projet regroupe la gestion des bénéficiaires et des virements, la découverte de services, une API Gateway, un assistant bancaire MCP et une interface Angular.

> **État du projet :** les tests ciblés des services backend et le build Angular ont réussi. La construction complète des images Docker et l’appel OpenAI avec une clé valide restent à confirmer. L’assistant fonctionne sans clé en mode local avec des réponses prédéfinies.

## Sommaire

- [Fonctionnalités](#fonctionnalités)
- [Architecture](#architecture)
- [Prérequis](#prérequis)
- [Lancement avec Docker Compose](#lancement-avec-docker-compose)
- [Lancement local](#lancement-local)
- [Tests](#tests)
- [API](#api)
- [Configuration OpenAI](#configuration-openai)
- [Documentation et rapport](#documentation-et-rapport)

## Fonctionnalités

- Gestion des bénéficiaires : création, consultation et validation des données.
- Gestion des virements : création et consultation, types normal et instantané, suivi des statuts.
- Découverte des services avec Eureka et routage centralisé avec Spring Cloud Gateway.
- Configuration centralisée avec Spring Cloud Config Server.
- Assistant bancaire exposant trois outils MCP en lecture seule et une API REST de conversation.
- Interface Angular pour consulter et gérer les bénéficiaires et les virements.
- Conteneurisation Docker Compose et workflow GitHub Actions pour les tests backend et le build frontend.

## Architecture

```mermaid
flowchart LR
    Browser[Navigateur] --> FE[Frontend Angular :4200]
    FE -->|/api| GW[API Gateway :8080]
    GW --> BS[Beneficiary Service :8081]
    GW --> TS[Transfer Service :8082]
    GW --> CB[Chatbot Service :8083]
    BS --> BDB[(H2)]
    TS --> TDB[(H2)]
    BS -. enregistrement .-> EU[Eureka :8761]
    TS -. enregistrement .-> EU
    CB -. enregistrement .-> EU
    GW -. découverte .-> EU
    CFG[Config Server :8888] -. configuration .-> BS
    CFG -. configuration .-> TS
    CFG -. configuration .-> CB
    CFG -. configuration .-> GW
    CB -->|lectures REST| BS
    CB -->|lectures REST| TS
    MCP[Client MCP] <-->|Streamable HTTP| CB
```

Le backend est écrit en Java 21 avec Spring Boot 3.3.5 et Spring Cloud 2023.0.3. Les services métier suivent une séparation commandes/lectures avec Axon Framework et des projections H2. Le chatbot fournit des outils de consultation uniquement; les opérations d’écriture restent dans les API métier.

Le diagramme de classes du domaine et les détails de conception sont disponibles dans [la documentation d’architecture](docs/architecture.md).

| Service | Port | Responsabilité |
|---|---:|---|
| `discovery-service` | 8761 | Registre Eureka |
| `config-service` | 8888 | Configuration centralisée |
| `beneficiary-service` | 8081 | API et projections des bénéficiaires |
| `transfer-service` | 8082 | API et projections des virements |
| `chatbot-service` | 8083 | API de conversation et serveur MCP |
| `gateway-service` | 8080 | Point d’entrée HTTP et routage |
| `frontend` | 4200 | Application Angular |

## Captures de l’application

### Tableau de bord

![Tableau de bord EnsetBank](docs/captures/frontend-dashboard.jpg)

### Gestion des bénéficiaires et des virements

Les captures ci-dessous présentent les formulaires de gestion. Elles illustrent l’interface; elles ne constituent pas une preuve d’enregistrement réussi d’une opération.

<p align="center">
  <img src="docs/captures/frontend-beneficiaries-redacted.jpg" alt="Formulaire bénéficiaire, RIB masqué" width="49%">
  <img src="docs/captures/frontend-transfer.jpg" alt="Formulaire de virement" width="49%">
</p>

### Assistant bancaire

![Réponse du chatbot via l’API REST](docs/captures/chatbot-api-response.jpg)

Cette capture démontre une réponse de l’API en mode local. Elle ne démontre pas un appel réel au modèle OpenAI; les accents dans la sortie du terminal sont affectés par l’encodage de la console.

## Prérequis

Pour le lancement local :

- Java 21
- Node.js 22 et npm
- Docker Desktop avec Docker Compose v2, pour le lancement conteneurisé

## Lancement avec Docker Compose

Depuis la racine du dépôt :

```powershell
docker compose up --build
```

Ouvrir ensuite :

- Interface : <http://localhost:4200>
- API Gateway : <http://localhost:8080>
- Tableau de bord Eureka : <http://localhost:8761>
- Config Server : <http://localhost:8888>

Arrêter les conteneurs avec `Ctrl+C`, ou les lancer en arrière-plan avec `docker compose up --build -d`, puis les arrêter avec :

```powershell
docker compose down
```

Compose démarre le chatbot sans clé OpenAI en mode local. Pour activer OpenAI, définir `OPENAI_API_KEY` dans l’environnement **avant** de lancer Compose. Ne jamais inscrire cette clé dans le dépôt, le README ou une capture d’écran.

> La configuration Compose est présente, mais la construction complète des images n’a pas encore été confirmée après le correctif du miroir Maven. Un échec de téléchargement Maven Central `HTTP 429` est une limitation de débit du dépôt, pas une erreur de clé OpenAI.

## Lancement local

Depuis la racine du dépôt, démarrer chaque commande dans un terminal séparé. Garder les terminaux ouverts et suivre cet ordre :

```powershell
.\mvnw.cmd -pl discovery-service spring-boot:run
```

```powershell
.\mvnw.cmd -pl beneficiary-service spring-boot:run
```

```powershell
.\mvnw.cmd -pl transfer-service spring-boot:run
```

```powershell
.\mvnw.cmd -pl chatbot-service spring-boot:run
```

```powershell
.\mvnw.cmd -pl gateway-service spring-boot:run
```

Pour lancer l’interface dans un autre terminal :

```powershell
Set-Location .\frontend
npm ci
npm start
```

L’application Angular est disponible sur <http://localhost:4200>. Son proxy de développement redirige `/api` vers la gateway sur le port 8080. Le Config Server peut être démarré séparément; les services possèdent également une configuration locale.

Si un port est déjà utilisé, ne démarrez pas une deuxième instance du service correspondant. Vérifier le processus qui écoute sur ce port ou arrêter l’instance existante.

## Tests

À la racine, exécuter les tests d’un service et de ses éventuels modules requis avec le wrapper Maven :

```powershell
.\mvnw.cmd -pl config-service -am test
.\mvnw.cmd -pl beneficiary-service -am test
.\mvnw.cmd -pl transfer-service -am test
.\mvnw.cmd -pl discovery-service -am test
.\mvnw.cmd -pl gateway-service -am test
.\mvnw.cmd -pl chatbot-service -am test
```

Build de production du frontend :

```powershell
Set-Location .\frontend
npm ci
npm run build
```

Résultats enregistrés pendant la réalisation : 1 test Config Server, 5 tests bénéficiaires, 6 tests virements, 1 test Eureka, 1 test gateway et 3 tests chatbot (17 tests au total, sans échec). Les captures ci-dessous documentent les résultats par module.

<details>
  <summary>Afficher les captures des tests backend</summary>

  **Config Server — test d’intégration dans l’IDE**

  ![Test d’intégration Config Server dans IntelliJ](docs/captures/config-service-ide-test.jpg)

  **Config Server — résultat Maven**

  ![Résultat Maven du Config Server](docs/captures/config-service-test.jpg)

  **Beneficiary Service — 5 tests**

  ![Résultats des tests bénéficiaires](docs/captures/beneficiary-tests.jpg)

  **Transfer Service — 6 tests**

  ![Résultats des tests virements](docs/captures/transfer-tests.jpg)

  **Discovery Service — 1 test**

  ![Résultat du test Eureka](docs/captures/discovery-tests.jpg)
</details>

En cas de limitation `HTTP 429` par Maven Central, créer un fichier de paramètres temporaire PowerShell pointant vers le miroir Google, puis passer `-s $settings` au wrapper :

```powershell
$settings = Join-Path $env:TEMP 'maven-google-central.xml'
@'
<settings xmlns="http://maven.apache.org/SETTINGS/1.2.0">
  <mirrors>
    <mirror>
      <id>google-maven-central</id>
      <mirrorOf>central</mirrorOf>
      <url>https://maven-central.storage-download.googleapis.com/maven2</url>
    </mirror>
  </mirrors>
</settings>
'@ | Set-Content $settings -Encoding utf8

.\mvnw.cmd -s $settings -pl chatbot-service -am test
```

## API

Les appels du frontend passent par `http://localhost:8080`. En développement local, le proxy Angular permet d’utiliser les chemins relatifs ci-dessous.

| Méthode | Chemin | Description |
|---|---|---|
| `GET` | `/api/beneficiaries` | Lister les bénéficiaires |
| `POST` | `/api/beneficiaries` | Créer un bénéficiaire |
| `GET` | `/api/beneficiaries/{id}` | Lire un bénéficiaire |
| `GET` | `/api/transfers` | Lister les virements |
| `POST` | `/api/transfers` | Créer un virement |
| `GET` | `/api/transfers/{id}` | Lire un virement |
| `PUT` | `/api/transfers/{id}/status` | Modifier son statut |
| `POST` | `/api/chat` | Envoyer un message au chatbot |

Exemple PowerShell pour interroger le chatbot :

```powershell
$body = @{ message = "Bonjour, que peux-tu faire ?" } | ConvertTo-Json
Invoke-RestMethod -Uri "http://localhost:8080/api/chat" `
  -Method Post -ContentType "application/json" -Body $body
```

Pour appeler directement le service chatbot, remplacer le port `8080` par `8083`.

## Configuration OpenAI

La clé est lue depuis la variable d’environnement `OPENAI_API_KEY`; le modèle par défaut est `gpt-4o-mini`, surchargeable via `OPENAI_MODEL`. Pour l’enregistrer uniquement dans le processus PowerShell courant, sans l’écrire dans le code :

```powershell
$env:OPENAI_API_KEY = Read-Host "Clé OpenAI"
.\mvnw.cmd -pl chatbot-service spring-boot:run
```

Ne pas partager la clé dans une conversation, un dépôt Git, une commande enregistrée ou une capture. Si une clé a été exposée, la révoquer et en générer une nouvelle. Sans clé, le chatbot démarre en mode local avec des réponses de démonstration; il n’effectue alors aucun appel au modèle OpenAI.

## Documentation et rapport

- [Architecture technique détaillée](docs/architecture.md)
- [Rapport PDF avec captures et résultats](rapport-projet.pdf)
- Dépôt GitHub : <https://github.com/houdariyad-etu-gif/riyad-houda-examen-sd-enset>
