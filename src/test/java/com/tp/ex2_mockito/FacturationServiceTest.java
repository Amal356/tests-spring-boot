package com.tp.ex2_mockito;

import com.tp.exception.EmployeNotFoundException;
import com.tp.model.Employe;
import com.tp.repository.EmployeRepository;
import com.tp.service.FacturationService;
import com.tp.service.NotificationService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Exercice 2 — Isolation avec Mockito
 * On simule ClientRepository et NotificationService
 * sans toucher à la base de données.
 */
@ExtendWith(MockitoExtension.class)
class FacturationServiceTest {

    @Mock
    EmployeRepository clientRepository;

    @Mock
    NotificationService notificationService;

    @InjectMocks
    FacturationService service;

    // ── Étape 2 : cas nominal ──────────────────────────────────

    @Test
    @DisplayName("Client existant → facture retournée non nulle")
    void genererFacture_clientExistant_devrait_retournerFacture() {
        Employe client = new Employe(1L, "Alice", "IT", 3500.0);
        when(clientRepository.findById(1L))
                .thenReturn(Optional.of(client));

        Employe resultat = service.genererFacture(1L, 250.0);

        assertThat(resultat).isNotNull();
        assertThat(resultat.getNom()).isEqualTo("Alice");
    }

    // ── Étape 3 : vérification des interactions ────────────────

    @Test
    @DisplayName("Facture générée → notification email envoyée une fois")
    void genererFacture_devrait_envoyerEmailUneSeuleFois() {
        Employe client = new Employe(1L, "Alice", "IT", 3500.0);
        when(clientRepository.findById(1L))
                .thenReturn(Optional.of(client));

        service.genererFacture(1L, 250.0);

        verify(notificationService, times(1))
                .envoyerEmail("Alice", "Votre facture : 250.0€");
    }

    // ── Étape 4 : cas d'erreur ─────────────────────────────────

    @Test
    @DisplayName("Client inexistant → exception levée, aucun email envoyé")
    void genererFacture_clientInexistant_devrait_lancerException() {
        when(clientRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.genererFacture(99L, 100.0))
                .isInstanceOf(EmployeNotFoundException.class)
                .hasMessageContaining("99");

        verify(notificationService, never())
                .envoyerEmail(any(), any());
    }
}