package com.tp.ex5_e2e;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

/**
 * Exercice 5 — Classe de base partagée pour les tests E2E (Étape 1)
 *
 * Utilise Testcontainers pour lancer un vrai conteneur PostgreSQL pendant les tests.
 * Le conteneur est déclaré static → il démarre une seule fois pour toute la suite
 * de tests (gain de temps, isolation garantie).
 *
 * Prérequis : Docker doit être installé et démarré sur la machine.
 *
 * Pourquoi Testcontainers plutôt que H2 ?
 *  - H2 simule SQL mais ne se comporte pas exactement comme PostgreSQL :
 *    types de données différents (ex: JSONB, UUID), fonctions absentes,
 *    comportements SQL divergents sur les contraintes ou les index.
 *  - Testcontainers lance un VRAI PostgreSQL en Docker, garantissant
 *    une fidélité maximale avec l'environnement de production.
 *  - Le conteneur est détruit automatiquement après les tests.
 *
 * Quand H2 reste approprié ?
 *  - Tests unitaires de Repository (@DataJpaTest) qui ne testent que
 *    des opérations CRUD simples sans SQL spécifique à PostgreSQL.
 *  - Tests très rapides où la fidélité production n'est pas critique.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
public abstract class AbstractIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres =
            new PostgreSQLContainer<>("postgres:16-alpine");
}
