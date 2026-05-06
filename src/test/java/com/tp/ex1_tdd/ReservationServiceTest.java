package com.tp.ex1_tdd;

import com.tp.service.ReservationService;
import org.junit.jupiter.api.*;
import static org.assertj.core.api.Assertions.*;

class ReservationServiceTest {

    ReservationService service;

    @BeforeEach
    void setUp() {
        service = new ReservationService();
    }

    @Test
    @DisplayName("Séjour 3 nuits sans remise → prix plein")
    void calculerPrixTotal_sejourCourt_devrait_appliquerPrixPlein() {
        double result = service.calculerPrixTotal(100.0, 3);
        assertThat(result).isEqualTo(300.0);
    }

    @Test
    @DisplayName("Séjour 7 nuits → remise 10%")
    void calculerPrixTotal_sejourLong_devrait_appliquerRemise() {
        double result = service.calculerPrixTotal(100.0, 7);
        assertThat(result).isEqualTo(630.0);
    }

    @Test
    @DisplayName("Prix négatif → exception")
    void calculerPrixTotal_prixNegatif_devrait_lancerException() {
        assertThatThrownBy(() ->
                service.calculerPrixTotal(-50.0, 3))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Dates valides → disponible")
    void verifierDisponibilite_datesValides_devrait_retournerTrue() {
        var debut = java.time.LocalDate.of(2025, 6, 1);
        var fin   = java.time.LocalDate.of(2025, 6, 5);
        assertThat(service.verifierDisponibilite(debut, fin))
                .isTrue();
    }

    @Test
    @DisplayName("Date nulle → exception")
    void verifierDisponibilite_dateNulle_devrait_lancerException() {
        assertThatThrownBy(() ->
                service.verifierDisponibilite(null, null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Code confirmation → format HOTEL-XXXXXX")
    void genererCodeConfirmation_devrait_retournerBonFormat() {
        String code = service.genererCodeConfirmation();
        assertThat(code)
                .startsWith("HOTEL-")
                .hasSize(12);
    }
}