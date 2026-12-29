# Bot Manager

Projet fil rouge de M2. L'application gère les données d'un serveur Discord :
les utilisateurs, les serveurs (guilds), les salons (channels) et les rôles.
Un bot répond aux messages sur Discord et peut traduire un texte.

Le projet est fait avec Quarkus, à partir du projet de départ du cours.

## Les trois services

```mermaid
flowchart LR
    D[Discord] <--> B[discord-service :8082]
    B -- REST --> A[application principale :8080]
    A -- REST --> I[ia-service :8081]
    A --> P[(PostgreSQL)]
    I -- REST --> L[LLM Gemini]
```

- `src` : l'API REST et la base de données
- `discord-service` : le bot Discord
- `ia-service` : la traduction avec Gemini

## Les données

```mermaid
classDiagram
    Guild "1" -- "0..*" Channel : contient
    Guild "1" -- "0..*" Role : définit
    class User {
        UUID id
        String discordId
        String username
        String displayName
        LocalDateTime joinedAt
    }
    class Guild {
        Long id
        String discordId
        String name
        String description
    }
    class Channel {
        Long id
        String discordId
        String name
        String type
    }
    class Role {
        Long id
        String discordId
        String name
    }
```

Une guild a plusieurs channels et plusieurs rôles.

## Lancer le projet

Il faut Java 21 et Docker.

Le token Discord et la clé de l'IA ne sont pas dans le code.
Ils sont lus dans les variables d'environnement `DISCORD_TOKEN` et `LLM_API_KEY`.

Démarrer la base de données :

```bash
docker compose up -d postgres
```

Puis lancer chaque service dans un terminal :

```bash
./mvnw quarkus:dev
./mvnw -f ia-service quarkus:dev
./mvnw -f discord-service quarkus:dev
```

La page Swagger est sur http://localhost:8080/swagger-ui

## Lancer avec Docker

Copier `.env.example` en `.env`, remplir le token et la clé, puis :

```bash
docker compose up --build
```

## Utiliser le bot

- `!ping` : le bot répond « Pong! »
- `!traduire Bonjour` : le bot traduit en anglais

Quand quelqu'un rejoint le serveur, il est ajouté dans la base et reçoit un rôle.

## Lancer les tests

```bash
./mvnw verify
./mvnw -f ia-service test
./mvnw -f discord-service test
```

Les tests sont aussi lancés par GitHub à chaque push.

## Ce qui reste à faire

- Les scripts Flyway pour créer les tables
- Créer sur Discord les rôles ajoutés avec l'API
