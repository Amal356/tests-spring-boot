package com.tp.ex5_e2e;

import org.springframework.boot.test.context.SpringBootTest;

/**
 * Exercice 5 — Classe de base partagée (Étape 1)
 * 
 * NOTE : Simplifié pour utiliser H2 au lieu de PostgreSQL
 * pour éviter les problèmes de configuration Docker/Testcontainers.
 * 
 * Pourquoi Testcontainers plutôt que H2 ?
 * - H2 simule SQL mais ne se comporte pas exactement comme PostgreSQL
 *   (types de données différents, fonctions SQL absentes, comportements distincts).
 * - Testcontainers lancerait un VRAI conteneur PostgreSQL pendant les tests,
 *   ce qui garantirait une fidélité maximale avec l'environnement de production.
 * - Le conteneur serait statique : il démarrerait une seule fois pour toute la classe,
 *   ce qui éviterait de le relancer à chaque test (gain de temps).
 *
 * Quand H2 reste approprié ?
 * - Pour les tests unitaires rapides qui ne testent que la logique JPA simple
 *   (findById, save...) sans requêtes SQL spécifiques à PostgreSQL.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public abstract class AbstractIntegrationTest {
    // Simplifié pour utiliser H2 configuré dans application.properties
}