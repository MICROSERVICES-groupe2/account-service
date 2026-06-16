# Bank Platform — Accounts Service

Ce microservice gère les comptes bancaires (Courant, Épargne, Mobile Money) de la plateforme bancaire, incluant la validation, les limites de transactions et l'historique quotidien des soldes.

## Spécifications & Technologies
*   **Port :** `8082`
*   **Technologies :** Java 17+, Spring Boot 3.x, PostgreSQL, Flyway, Actuator, Resilience4j
*   **Santé du service :** `GET http://localhost:8082/actuator/health` (doit retourner `{"status":"UP"}`)

## Structure du Projet
```text
accounts-service/
├── docker/                 # Configurations Docker (Dockerfile & Compose)
├── src/
│   ├── main/
│   │   ├── java/           # Code source Java (Controllers, Services, Models)
│   │   └── resources/      # Configuration application & Migrations Flyway
│   └── test/               # Suite de tests (JUnit 5 & Mockito)
└── pom.xml                 # Fichier de build Maven
```

## Démarrage rapide

### 1. Compilation & Tests
```bash
mvn clean test
```

### 2. Lancement local (Dev)
Assurez-vous d'avoir configuré vos accès PostgreSQL locaux dans les properties ou utilisez Docker :
```bash
mvn spring-boot:run
```

### 3. Lancement via Docker Compose (avec base PostgreSQL incluse)
```bash
docker compose -f docker/docker-compose.yml up --build -d
```