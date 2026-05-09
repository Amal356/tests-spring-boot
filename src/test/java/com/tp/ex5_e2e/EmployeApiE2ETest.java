package com.tp.ex5_e2e;

import com.tp.dto.EmployeDTO;
import com.tp.model.Employe;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Exercice 5 — Tests de bout en bout (E2E) avec Testcontainers
 *
 * Ce test couvre le parcours complet :
 *   Requête HTTP → EmployeController → EmployeService → PostgreSQL (Docker)
 *
 * Prérequis : Docker doit être installé et démarré sur la machine.
 * Le conteneur PostgreSQL démarre automatiquement avant les tests
 * et est détruit automatiquement après.
 *
 * Scénarios couverts :
 *  - Étape 2 : créer un employé (POST) puis le récupérer (GET) → 201 + 200
 *  - Étape 3 : créer un employé, le supprimer (DELETE), vérifier 404
 */
class EmployeApiE2ETest extends AbstractIntegrationTest {

    @Autowired
    TestRestTemplate restTemplate;

    // ── Étape 2 : créer puis récupérer un employé ─────────────

    @Test
    @DisplayName("E2E : créer un employé puis le récupérer par son id")
    void creerPuisRecupererEmploye() {

        // 1. Créer un employé via POST /api/employes
        EmployeDTO dto = new EmployeDTO("Salah", "Informatique", 3500.0);

        ResponseEntity<Employe> creation = restTemplate.postForEntity(
                "/api/employes", dto, Employe.class);

        // Vérifier que le statut est 201 Created
        assertThat(creation.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(creation.getBody()).isNotNull();

        Long idCree = creation.getBody().getId();
        assertThat(idCree).isNotNull();

        // 2. Récupérer l'employé via GET /api/employes/{id}
        ResponseEntity<Employe> recuperation = restTemplate.getForEntity(
                "/api/employes/" + idCree, Employe.class);

        // Vérifier que le statut est 200 et que le nom correspond
        assertThat(recuperation.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(recuperation.getBody()).isNotNull();
        assertThat(recuperation.getBody().getNom()).isEqualTo("Salah");
        assertThat(recuperation.getBody().getDepartement()).isEqualTo("Informatique");
    }

    // ── Étape 3 : créer puis supprimer un employé ─────────────

    @Test
    @DisplayName("E2E : créer un employé, le supprimer, vérifier 404")
    void creerPuisSupprimerEmploye() {

        // 1. Créer un employé
        EmployeDTO dto = new EmployeDTO("Eya", "RH", 2800.0);

        ResponseEntity<Employe> creation = restTemplate.postForEntity(
                "/api/employes", dto, Employe.class);

        assertThat(creation.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        Long idCree = creation.getBody().getId();

        // 2. Supprimer l'employé via DELETE /api/employes/{id}
        restTemplate.delete("/api/employes/" + idCree);

        // 3. Vérifier que le GET retourne bien 404
        ResponseEntity<Employe> recuperation = restTemplate.getForEntity(
                "/api/employes/" + idCree, Employe.class);

        assertThat(recuperation.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }
}
