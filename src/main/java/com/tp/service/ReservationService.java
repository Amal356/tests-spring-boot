package com.tp.service;

import java.time.LocalDate;

public class ReservationService {

    public double calculerPrixTotal(
            double prixParNuit, int nombreNuits) {
        if (prixParNuit < 0) {
            throw new IllegalArgumentException(
                    "Le prix par nuit ne peut pas être négatif");
        }
        double total = prixParNuit * nombreNuits;
        if (nombreNuits >= 7) {
            total = total * 0.90;
        }
        return total;
    }

    public boolean verifierDisponibilite(
            LocalDate debut, LocalDate fin) {
        if (debut == null || fin == null) {
            throw new IllegalArgumentException(
                    "Les dates ne peuvent pas être nulles");
        }
        return fin.isAfter(debut);
    }

    public String genererCodeConfirmation() {
        int code = (int)(Math.random() * 900000) + 100000;
        return "HOTEL-" + code;
    }
}