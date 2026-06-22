# Accounts Service — Plan d'Implémentation Complet

**Service :** bank-platform-accounts  
**Port :** 8082  
**Base de données :** PostgreSQL  
**Langage :** Java 17 / Spring Boot 3.x  
**Phases plan :** P1.7 → P1.11

---

## Table des Matières

1. [T1 — Initialisation](#t1--initialisation)
2. [T2 — Modélisation](#t2--modélisation)
3. [T3 — Endpoints REST](#t3--endpoints-rest)
4. [T4 — Communication Inter-Services](#t4--communication-inter-services)
5. [T5 — Tests + Dockerisation](#t5--tests--dockerisation)
6. [Ordre d'implémentation recommandé](#ordre-dimplémentation-recommandé)

---

## T1 — Initialisation

> P1.7 — Projet Spring Boot avec WebFlux

- [ ] Générer le projet via Spring Initializr :
  - Java 17, Spring Boot 3.x, Maven
  - Group : `com.bankplatform`, Artifact : `accounts-service`
- [ ] Ajouter les dépendances Maven :
  - `spring-boot-starter-web`
  - `spring-boot-starter-data-jpa`
  - `spring-boot-starter-webflux` (pour WebClient non-bloquant)
  - `spring-boot-starter-validation`
  - `postgresql` (driver)
  - `lombok`
  - `spring-boot-starter-actuator`
  - `flyway-core`
  - `resilience4j-spring-boot3`
  - `micrometer-registry-prometheus`
  - `opentelemetry-spring-boot-starter`
- [ ] Configurer `application.yml` :
  - DataSource PostgreSQL via variables d'env
  - Port : `8082`
  - Logging JSON structuré
  - URL client-service : `CLIENT_SERVICE_URL` (env var)
  - Timeout WebClient : 5s
- [ ] Vérifier le démarrage : `GET http://localhost:8082/actuator/health` → `{"status":"UP"}`

---

## T2 — Modélisation

> P1.8 — Entités JPA et migrations Flyway

- [ ] Créer l'entité `Account` :

  | Champ | Type | Contrainte |
  |-------|------|------------|
  | `id` | UUID | PK, généré |
  | `clientId` | UUID | NOT NULL (référence client-service) |
  | `type` | Enum | EPARGNE / COURANT / MOBILE_MONEY |
  | `solde` | **BigDecimal** | NOT NULL — JAMAIS float/double |
  | `devise` | Enum | XAF / EUR / USD |
  | `statut` | Enum | ACTIVE / SUSPENDED / CLOSED |
  | `dateCreation` | LocalDateTime | auto |
  | `dateCloture` | LocalDateTime | nullable |

- [ ] Créer l'entité `AccountType` (règles par opérateur) :

  | Champ | Type | Description |
  |-------|------|-------------|
  | `id` | UUID | PK |
  | `operatorId` | UUID | Opérateur concerné |
  | `type` | Enum | EPARGNE / COURANT / MOBILE_MONEY |
  | `plafondDepot` | BigDecimal | Plafond de dépôt |
  | `plafondRetrait` | BigDecimal | Plafond de retrait |
  | `plafondSolde` | BigDecimal | Solde maximum autorisé |
  | `fraisGestion` | BigDecimal | Frais mensuels |

- [ ] Créer l'entité `BalanceHistory` (snapshot quotidien) :

  | Champ | Type | Description |
  |-------|------|-------------|
  | `id` | UUID | PK |
  | `accountId` | UUID | FK → Account |
  | `solde` | BigDecimal | Solde au moment du snapshot |
  | `date` | LocalDate | Date du snapshot |

- [ ] Créer les migrations Flyway :
  - `V1__create_accounts_table.sql`
  - `V2__create_account_types_table.sql`
  - `V3__create_balance_history_table.sql`

---

## T3 — Endpoints REST

> P1.9 — API RESTful avec DTOs

- [ ] Créer les DTOs :
  - `AccountRequest` — création de compte
  - `AccountResponse` — réponse API (avec solde)
  - `BalanceUpdateRequest` — mise à jour du solde
  - `BalanceHistoryResponse`

- [ ] Implémenter les endpoints :

  | Méthode | Endpoint | Description |
  |---------|----------|-------------|
  | POST | `/api/accounts` | Créer un compte (vérifier existence client) |
  | GET | `/api/accounts/{id}` | Détail compte + solde |
  | GET | `/api/accounts/client/{clientId}` | Tous les comptes d'un client |
  | PUT | `/api/accounts/{id}/suspend` | Suspendre un compte |
  | PUT | `/api/accounts/{id}/close` | Clôturer un compte |
  | PUT | `/api/accounts/{id}/balance` | Mettre à jour le solde (appelé par transaction-service) |
  | GET | `/api/accounts/{id}/history` | Historique des soldes (BalanceHistory) |

- [ ] Documenter avec OpenAPI/Swagger

---

## T4 — Communication Inter-Services

> P1.10 — WebClient + Resilience4j

- [ ] Configurer un bean `WebClient` pour appeler client-service :
  ```java
  WebClient.builder()
      .baseUrl(clientServiceUrl)
      .defaultHeader("Content-Type", "application/json")
      .build()
  ```
- [ ] Lors de la création d'un compte : appeler `GET {client-service}/api/clients/{clientId}` pour vérifier l'existence du client
- [ ] Gérer les erreurs de communication :
  - Client non trouvé (404) → retourner `400 Bad Request`
  - client-service down → retourner `503 Service Unavailable`
- [ ] Ajouter `@CircuitBreaker(name = "clientService", fallbackMethod = "clientServiceFallback")` sur l'appel WebClient
- [ ] Configurer Resilience4j dans `application.yml` :
  - `slidingWindowSize: 5`
  - `failureRateThreshold: 50`
  - `waitDurationInOpenState: 10s`
- [ ] Propager le `X-Trace-Id` dans les headers sortants

---

## T5 — Tests + Dockerisation

> P1.11

- [ ] **Tests unitaires** (JUnit 5 + Mockito) :
  - [ ] `AccountServiceTest` — logique de création (vérification plafonds)
  - [ ] `AccountServiceTest` — validation solde (BigDecimal, jamais négatif)
  - [ ] `BalanceHistoryServiceTest` — snapshot quotidien
  - [ ] `CircuitBreakerTest` — comportement quand client-service est down

- [ ] **Tests d'intégration** (@SpringBootTest + TestContainers) :
  - [ ] `AccountRepositoryTest` — CRUD PostgreSQL réel
  - [ ] `AccountControllerIT` — test des endpoints HTTP
  - [ ] Mock WireMock du client-service pour les tests d'intégration

- [ ] **Dockerisation** :
  - [ ] Créer `docker/Dockerfile` multi-stage (maven:3.9 → eclipse-temurin:17-jre)
  - [ ] Créer `docker/docker-compose.yml` : accounts-service + postgres-accounts
  - [ ] Tester : `docker compose up` → `GET http://localhost:8082/actuator/health`

---

## Ordre d'implémentation recommandé

| # | Tâche | Dépendance | Durée estimée |
|---|-------|------------|---------------|
| 1 | T1 — Initialisation | — | 1h |
| 2 | T2 — Modélisation + migrations | T1 | 2h |
| 3 | T3 — Endpoints REST + DTOs | T2 | 2h |
| 4 | T4 — Communication inter-services | T3 | 2h |
| 5 | T5 — Tests unitaires | T3, T4 | 2h |
| 6 | T5 — Tests d'intégration | T3 | 2h |
| 7 | T5 — Dockerisation | Tout | 1h |

**Durée totale estimée : 3–4 jours** (conforme plan P1.7 → P1.11)

---

## Critères de validation production

- [ ] `GET /actuator/health` retourne `{"status":"UP"}`
- [ ] Soldes stockés en `BigDecimal` (jamais float/double)
- [ ] Création de compte vérifie l'existence du client via client-service
- [ ] Circuit breaker actif : réponse dégradée si client-service est indisponible
- [ ] Plafonds (dépôt, retrait, solde) respectés par la logique métier
- [ ] Migrations Flyway propres au démarrage
- [ ] Couverture tests ≥ 70%
- [ ] `docker compose up` démarre sans erreur
