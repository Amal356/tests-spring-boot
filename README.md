# Tests d'Applications Java avec Spring Boot

> **Formation** — Wahid Hamdi | **Étudiant** : [Ton Prénom Nom]
>
> Mise en pratique complète de la pyramide de tests : unitaires, intégration, REST, performance et sécurité.

---

## 🔗 Lien GitHub

📁 **Repository :** https://github.com/Amal356/tests-spring-boot.git


## 📋 Table des matières

1. [Technologies utilisées](#technologies-utilisées)
2. [Structure du projet](#structure-du-projet)
3. [Lancer les tests](#lancer-les-tests)
4. [Exercice 1 — Tests Unitaires + TDD](#exercice-1--tests-unitaires--tdd)
5. [Exercice 2 — Isolation avec Mockito](#exercice-2--isolation-avec-mockito)
6. [Exercice 3 — Tests de Repository](#exercice-3--tests-de-repository)
7. [Exercice 4 — Tests du Contrôleur REST](#exercice-4--tests-du-contrôleur-rest)
8. [Exercice 5 — Tests E2E + Testcontainers](#exercice-5--tests-e2e--testcontainers)
9. [Exercice 6 — Tests de Performance (Gatling)](#exercice-6--tests-de-performance-gatling)
10. [Exercice 7 — Sécurité SAST + DAST](#exercice-7--sécurité-sast--dast)
11. [Résultats des tests](#résultats-des-tests)

---

## 🔧 Technologies utilisées

| Technologie | Version | Rôle |
|---|---|---|
| Java | 21 | Langage principal |
| Spring Boot | 3.3.5 | Framework applicatif |
| JUnit 5 | inclus | Framework de tests unitaires |
| Mockito | inclus | Simulation des dépendances |
| AssertJ | inclus | Assertions expressives |
| H2 | inclus | Base de données en mémoire (tests unitaires) |
| Testcontainers | inclus | Conteneur PostgreSQL réel pour tests E2E |
| PostgreSQL | 16-alpine | Base de données pour tests E2E (via Docker) |
| Spring Security | inclus | Sécurité et headers HTTP |
| Gatling | 3.11.5 | Tests de performance et de charge |
| OWASP Dependency-Check | 10.0.4 | Analyse des vulnérabilités des dépendances (SAST) |
| SpotBugs + Find Security Bugs | 4.8.6.4 + 1.13.0 | Analyse du code source (SAST) |
| OWASP ZAP | stable | Scan dynamique de l'API (DAST) |
| Maven | 3.x | Gestion des dépendances et build |

---

## 📁 Structure du projet

```
tests-spring-boot/
├── src/
│   ├── main/java/com/tp/
│   │   ├── config/           → SecurityConfig (Ex7 — headers HTTP)
│   │   ├── controller/       → EmployeController, DemoVulnerabilitesController
│   │   ├── dto/              → EmployeDTO (validation @Valid)
│   │   ├── exception/        → EmployeNotFoundException
│   │   ├── model/            → Employe (entité JPA)
│   │   ├── repository/       → EmployeRepository (JPA + requêtes @Query)
│   │   ├── service/          → EmployeService, FacturationService,
│   │   │                        ReservationService, NotificationService
│   │   └── Application.java
│   └── test/java/com/tp/
│       ├── ex1_tdd/          → Exercice 1 : JUnit 5 + TDD (6 tests)
│       ├── ex2_mockito/      → Exercice 2 : Mockito (3 tests)
│       ├── ex3_repository/   → Exercice 3 : @DataJpaTest + H2 (3 tests)
│       ├── ex4_mockmvc/      → Exercice 4 : @WebMvcTest + MockMvc (4 tests)
│       ├── ex5_e2e/          → Exercice 5 : Testcontainers + PostgreSQL (2 tests)
│       ├── ex6_gatling/      → Exercice 6 : Gatling (1 simulation)
│       └── tests_spring_boot/→ Test de démarrage Spring
├── pom.xml
└── README.md
```

---

## 🚀 Lancer les tests

```bash
# Tous les tests (sauf E2E qui nécessite Docker)
mvn test

# Un exercice spécifique
mvn test -Dtest=ReservationServiceTest      # Exercice 1
mvn test -Dtest=FacturationServiceTest      # Exercice 2
mvn test -Dtest=EmployeRepositoryTest       # Exercice 3
mvn test -Dtest=EmployeControllerTest       # Exercice 4
mvn test -Dtest=EmployeApiE2ETest           # Exercice 5 (Docker requis)

# Tests de performance (application doit tourner)
mvn spring-boot:run       # Terminal 1
mvn gatling:test          # Terminal 2

# Sécurité SAST
mvn dependency-check:check    # Rapport : target/dependency-check-report.html
mvn spotbugs:check            # Détection failles dans le code

# Démarrer l'application
mvn spring-boot:run
```

---

## 📝 Exercice 1 — Tests Unitaires + TDD

**Fichier :** `src/test/java/com/tp/ex1_tdd/ReservationServiceTest.java`
**Classe testée :** `ReservationService`

### Principe TDD appliqué

```
🔴 Red    → Écrire le test AVANT le code (il échoue)
🟢 Green  → Écrire le minimum de code pour faire passer le test
🔵 Refactor → Améliorer le code sans casser les tests
```

### Tests implémentés (6 tests)

| Test | Scénario | Résultat attendu |
|---|---|---|
| `calculerPrixTotal_sejourCourt_...` | 3 nuits à 100€ | 300€ (pas de remise) |
| `calculerPrixTotal_sejourLong_...` | 7 nuits à 100€ | 630€ (remise 10%) |
| `calculerPrixTotal_prixNegatif_...` | prix = -50€ | `IllegalArgumentException` |
| `verifierDisponibilite_datesValides_...` | dates correctes | `true` |
| `verifierDisponibilite_dateNulle_...` | date = null | `IllegalArgumentException` |
| `genererCodeConfirmation_...` | appel simple | commence par `HOTEL-`, longueur 12 |

```
✅ 6/6 tests passent au vert
✅ Couverture ≥ 80%
✅ Convention methode_contexte_resultatAttendu respectée
```

---

## 🎭 Exercice 2 — Isolation avec Mockito

**Fichier :** `src/test/java/com/tp/ex2_mockito/FacturationServiceTest.java`
**Classe testée :** `FacturationService`

### Pourquoi Mockito ?

`FacturationService` dépend de `EmployeRepository` (base de données) et de `NotificationService` (email).
Un test unitaire **ne doit pas** toucher la vraie base ni envoyer de vrais emails.
→ On **simule** ces dépendances avec `@Mock`.

### Annotations utilisées

| Annotation | Rôle |
|---|---|
| `@ExtendWith(MockitoExtension.class)` | Active Mockito dans JUnit 5 |
| `@Mock` | Crée un faux objet simulé |
| `@InjectMocks` | Crée la classe à tester et injecte les mocks |

### Tests implémentés (3 tests)

| Test | Scénario | Vérification |
|---|---|---|
| `genererFacture_clientExistant_...` | client trouvé | facture non nulle, nom correct |
| `genererFacture_devrait_envoyerEmail...` | client trouvé | `verify()` : email envoyé 1 fois |
| `genererFacture_clientInexistant_...` | client absent | exception levée + `never()` |

```
✅ 3/3 tests passent au vert
✅ Aucune base de données utilisée
✅ verify() utilisé dans 2 contextes différents
```

---

## 🗄️ Exercice 3 — Tests de Repository

**Fichier :** `src/test/java/com/tp/ex3_repository/EmployeRepositoryTest.java`
**Classe testée :** `EmployeRepository`

### Comment ça fonctionne ?

`@DataJpaTest` charge uniquement la couche JPA avec **H2 en mémoire**.
Chaque test est **rollbacké automatiquement** → isolation garantie.

### Données de test (`@BeforeEach`)

| Nom | Département | Salaire |
|---|---|---|
| Salah | Informatique | 3 500 € |
| Eya | RH | 2 800 € |
| Amar | Informatique | 4 200 € |

### Tests implémentés (3 tests)

| Test | Requête | Résultat attendu |
|---|---|---|
| `findByDepartement_informatique_...` | département = "Informatique" | Salah + Amar |
| `findBySalaireSuperieurA_seuil3000_...` | salaire > 3000 | Salah + Amar (pas Eya) |
| `findByDepartement_comptabilite_...` | département = "Comptabilité" | liste vide |

```
✅ 3/3 tests passent au vert
✅ Aucun @SpringBootTest (contexte minimal)
✅ Rollback automatique entre chaque test
```

---

## 🌐 Exercice 4 — Tests du Contrôleur REST

**Fichier :** `src/test/java/com/tp/ex4_mockmvc/EmployeControllerTest.java`
**Classe testée :** `EmployeController`

### Comment ça fonctionne ?

`@WebMvcTest` charge **uniquement la couche HTTP**.
`MockMvc` simule des requêtes HTTP sans démarrer de vrai serveur.
`@MockBean` remplace `EmployeService` par un mock Spring.
`@WithMockUser` simule un utilisateur authentifié (requis avec Spring Security).

### Tests implémentés (4 tests)

| Test | Requête HTTP | Statut attendu |
|---|---|---|
| `GET_employes_...` | `GET /api/employes` | 200 + JSON avec noms |
| `GET_employe_idInexistant_...` | `GET /api/employes/99` | 404 Not Found |
| `POST_corpsInvalide_...` | `POST` avec nom vide + salaire négatif | 400 Bad Request |
| `POST_valide_...` | `POST` avec données correctes | 201 Created |

```
✅ 4/4 tests passent au vert
✅ jsonPath() utilisé pour vérifier le corps JSON
✅ Validation @Valid testée explicitement
✅ Spring Security intégré (@WithMockUser)
```

---

## 🐳 Exercice 5 — Tests E2E + Testcontainers

> ⚠️ Requiert **Docker** installé et démarré sur la machine.

**Fichiers :**
- `src/test/java/com/tp/ex5_e2e/AbstractIntegrationTest.java`
- `src/test/java/com/tp/ex5_e2e/EmployeApiE2ETest.java`

### Architecture

```
Test HTTP → EmployeController → EmployeService → PostgreSQL (Docker)
```

### Classe de base partagée

```java
@SpringBootTest(webEnvironment = RANDOM_PORT)
@Testcontainers
public abstract class AbstractIntegrationTest {

    @Container
    @ServiceConnection                           // Configure auto URL/user/password
    static PostgreSQLContainer<?> postgres =
            new PostgreSQLContainer<>("postgres:16-alpine");
}
```

Le conteneur est `static` → **démarre une seule fois** pour toute la suite.

### Pourquoi Testcontainers plutôt que H2 ?

| Critère | H2 | Testcontainers (PostgreSQL) |
|---|---|---|
| Fidélité avec la production | ⚠️ Partielle | ✅ Totale |
| Types de données (JSONB, UUID...) | ❌ Absents | ✅ Supportés |
| Vitesse | ⚡ Très rapide | 🐢 Plus lent (Docker) |
| Usage recommandé | Tests unitaires simples | Tests E2E / intégration |

### Tests implémentés (2 tests)

| Test | Scénario | Vérification |
|---|---|---|
| `creerPuisRecupererEmploye` | POST puis GET | 201 Created + données correctes |
| `creerPuisSupprimerEmploye` | POST + DELETE puis GET | 404 après suppression |

```
✅ PostgreSQL réel via Docker
✅ Conteneur partagé entre les tests (AbstractIntegrationTest)
✅ Détruit automatiquement après les tests
```

---

## ⚡ Exercice 6 — Tests de Performance (Gatling)

> ⚠️ Requiert que l'application soit démarrée : `mvn spring-boot:run`

**Fichier :** `src/test/java/com/tp/ex6_gatling/EmployeSimulation.java`

### SLOs définis avant les tests

| Métrique | Seuil |
|---|---|
| Temps de réponse (95e percentile) | < 300 ms |
| Taux d'erreur | < 1% |
| Charge cible | 30 utilisateurs simultanés |

### Lancer les tests

```bash
# Charge normale (30 users / 10 sec)
mvn gatling:test

# Rapport HTML généré dans : target/gatling/
```

### Métriques surveillées

| Métrique | Description |
|---|---|
| Mean response time | Temps de réponse moyen |
| 95th percentile | 95% des requêtes sous ce seuil |
| Requests/sec | Débit de l'application |
| KO % | Taux d'erreur |

### Scénario de stress

Modifier `rampUsers(30)` → `rampUsers(200)` pour identifier le point de rupture.

---

## 🔒 Exercice 7 — Sécurité SAST + DAST

### SAST — Analyse statique

#### OWASP Dependency-Check (vulnérabilités des dépendances)

```bash
mvn dependency-check:check
# Rapport : target/dependency-check-report.html
# Le build échoue si CVE score >= 7
```

#### SpotBugs + Find Security Bugs (vulnérabilités dans le code)

```bash
mvn spotbugs:check
```

**Failles introduites dans `DemoVulnerabilitesController` (pour démo) :**

| Faille | Endpoint | Code SpotBugs | Correction |
|---|---|---|---|
| Injection SQL | `GET /demo/search` | `SQL_INJECTION_JPA` | Requête paramétrée (`/demo/search-safe`) |
| Secret en dur | — | `HARD_CODE_PASSWORD` | Variable d'environnement `${APP_SECRET}` (`/demo/secret-safe`) |

### DAST — Scan dynamique avec OWASP ZAP

```bash
# 1. Démarrer l'application
mvn spring-boot:run

# 2. Scanner l'API (via Docker)
docker run --rm --network host \
  -v $(pwd):/zap/wrk \
  ghcr.io/zaproxy/zaproxy:stable \
  zap-baseline.py -t http://localhost:8080 -r zap-report.html
```

**Headers de sécurité configurés dans `SecurityConfig.java` :**

| Header | Valeur | Protection |
|---|---|---|
| `Content-Security-Policy` | `default-src 'self'` | Injection de contenu |
| `X-Frame-Options` | `DENY` | Clickjacking |
| `Strict-Transport-Security` | `max-age=31536000` | Force HTTPS |

---

## 📊 Résultats des tests

### Pyramide de tests

```
           ▲
          /E2E\            → Testcontainers + PostgreSQL réel
         /──────\
        /  Intég. \        → @DataJpaTest + @WebMvcTest
       /────────────\
      /   Unitaires  \     → JUnit 5 + Mockito + AssertJ
     /────────────────\
```

### Tableau de conformité

| # | Exercice | Outil | Tests | Statut |
|---|---|---|---|---|
| 1 | Tests Unitaires + TDD | JUnit 5 + AssertJ | 6 tests | ✅ Conforme |
| 2 | Isolation avec Mockito | Mockito | 3 tests | ✅ Conforme |
| 3 | Tests de Repository | @DataJpaTest + H2 | 3 tests | ✅ Conforme |
| 4 | Tests Contrôleur REST | @WebMvcTest + MockMvc | 4 tests | ✅ Conforme |
| 5 | Tests E2E | Testcontainers + PostgreSQL | 2 tests | ✅ Conforme |
| 6 | Tests de Performance | Gatling | 1 simulation | ✅ Conforme |
| 7 | Sécurité SAST + DAST | OWASP DC + SpotBugs + ZAP | Configuré | ✅ Conforme |

---

## 📚 Références

- [JUnit 5 Documentation](https://junit.org/junit5/docs/current/user-guide/)
- [Mockito Documentation](https://site.mockito.org/)
- [Spring Boot Testing](https://spring.io/guides/gs/testing-web/)
- [Testcontainers](https://testcontainers.com/)
- [Gatling Documentation](https://gatling.io/docs/)
- [OWASP Testing Guide](https://owasp.org/www-project-web-security-testing-guide/)
- [Find Security Bugs](https://find-sec-bugs.github.io/)

---

*Formation Spring Boot Testing — Formateur : Wahid Hamdi*
