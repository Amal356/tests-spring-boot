package com.tp.ex3_repository;

import com.tp.model.Employe;
import com.tp.repository.EmployeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.List;

import static org.assertj.core.api.Assertions.*;

/**
 * Exercice 3 — Tests de Repository avec @DataJpaTest
 * Spring lance uniquement la couche JPA avec H2 en mémoire.
 * Chaque test est rollbacké automatiquement → isolation garantie.
 */
@DataJpaTest
class EmployeRepositoryTest {

    @Autowired
    EmployeRepository repository;

    // ── Étape 1 : données de test ──────────────────────────────

    @BeforeEach
    void setUp() {
        repository.save(new Employe(null, "Salah", "Informatique", 3500.0));
        repository.save(new Employe(null, "Eya",   "RH",           2800.0));
        repository.save(new Employe(null, "Amar",  "Informatique", 4200.0));
    }

    // ── Étape 2 : findByDepartement ───────────────────────────

    @Test
    @DisplayName("Recherche Informatique → 2 employés : Salah et Amar")
    void findByDepartement_informatique_devrait_retourner2Employes() {
        List<Employe> result = repository.findByDepartement("Informatique");

        assertThat(result)
                .hasSize(2)
                .extracting(Employe::getNom)
                .containsExactlyInAnyOrder("Salah", "Amar");
    }

    // ── Étape 3 : findBySalaireSuperieurA ─────────────────────

    @Test
    @DisplayName("Salaire > 3000 → Salah et Amar, pas Eya")
    void findBySalaireSuperieurA_seuil3000_devrait_exclureEya() {
        List<Employe> result = repository.findBySalaireSuperieurA(3000.0);

        assertThat(result)
                .hasSize(2)
                .extracting(Employe::getNom)
                .containsExactlyInAnyOrder("Salah", "Amar");
    }

    // ── Étape 4 : département inexistant ──────────────────────

    @Test
    @DisplayName("Département Comptabilité inexistant → liste vide")
    void findByDepartement_comptabilite_devrait_retournerListeVide() {
        List<Employe> result = repository.findByDepartement("Comptabilité");

        assertThat(result).isEmpty();
    }
}