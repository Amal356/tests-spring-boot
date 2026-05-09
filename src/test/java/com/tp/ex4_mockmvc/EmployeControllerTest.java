package com.tp.ex4_mockmvc;

import com.tp.controller.EmployeController;
import com.tp.exception.EmployeNotFoundException;
import com.tp.model.Employe;
import com.tp.service.EmployeService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.tp.config.SecurityConfig;

/**
 * Exercice 4 — Tests du Contrôleur REST avec MockMvc
 *
 * @WebMvcTest charge uniquement la couche HTTP (pas de base de données).
 * EmployeService est mocké avec @MockBean.
 * @WithMockUser simule un utilisateur authentifié (requis avec Spring Security).
 */
@WebMvcTest(EmployeController.class)
@Import(SecurityConfig.class)
class EmployeControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockBean
    EmployeService service;

    // ── Étape 2 : GET /api/employes ───────────────────────────

    @Test
    @WithMockUser
    @DisplayName("GET /api/employes → 200 avec liste des employés")
    void GET_employes_devrait_retourner200AvecListe() throws Exception {
        when(service.getProduits()).thenReturn(List.of(
                new Employe(1L, "Salah", "Informatique", 3500.0),
                new Employe(2L, "Eya",   "RH",           2800.0)
        ));

        mockMvc.perform(get("/api/employes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nom").value("Salah"))
                .andExpect(jsonPath("$[1].nom").value("Eya"));
    }

    // ── Étape 3 : GET /api/employes/{id} introuvable ──────────

    @Test
    @WithMockUser
    @DisplayName("GET /api/employes/99 → 404 Not Found")
    void GET_employe_idInexistant_devrait_retourner404() throws Exception {
        when(service.trouverParId(99L))
                .thenThrow(new EmployeNotFoundException("Employé introuvable : 99"));

        mockMvc.perform(get("/api/employes/99"))
                .andExpect(status().isNotFound());
    }

    // ── Étape 4 : POST avec corps invalide ────────────────────

    @Test
    @WithMockUser
    @DisplayName("POST corps invalide (nom vide, salaire négatif) → 400")
    void POST_corpsInvalide_devrait_retourner400() throws Exception {
        String json = "{\"nom\": \"\", \"departement\": \"IT\", \"salaire\": -500}";

        mockMvc.perform(post("/api/employes")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());

        verify(service, never()).creer(any());
    }

    // ── POST valide → 201 Created ─────────────────────────────

    @Test
    @WithMockUser
    @DisplayName("POST valide → 201 Created avec l'employé créé")
    void POST_valide_devrait_retourner201() throws Exception {
        Employe cree = new Employe(3L, "Amar", "Informatique", 4200.0);
        when(service.creer(any())).thenReturn(cree);

        String json = "{\"nom\": \"Amar\", \"departement\": \"Informatique\", \"salaire\": 4200}";

        mockMvc.perform(post("/api/employes")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nom").value("Amar"))
                .andExpect(jsonPath("$.salaire").value(4200.0));
    }
}
