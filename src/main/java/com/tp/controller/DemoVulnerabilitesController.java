package com.tp.controller;

import jakarta.persistence.EntityManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Classe de démonstration pour l'Exercice 7 - Tests de Sécurité
 * Contient intentionnellement des vulnérabilités pour les tests SAST
 */
@RestController
@RequestMapping("/demo")
public class DemoVulnerabilitesController {

    @Autowired
    private EntityManager em;

    // Faille 1 : injection SQL via concaténation directe (à corriger pour les tests)
    @GetMapping("/search")
    public List rechercher(@RequestParam String nom) {
        return em.createQuery("SELECT e FROM Employe e WHERE e.nom = '" + nom + "'", com.tp.model.Employe.class)
                .getResultList();
    }

    // Faille 2 : secret en dur dans le code (à corriger pour les tests)
    private static final String API_SECRET = "MonSecretSuperConfidentiel123!";

    @GetMapping("/secret")
    public String getSecret() {
        return API_SECRET;
    }

    // Version corrigée de la recherche (pour après correction)
    @GetMapping("/search-safe")
    public List rechercherSecurise(@RequestParam String nom) {
        return em.createQuery("SELECT e FROM Employe e WHERE e.nom = :nom", com.tp.model.Employe.class)
                .setParameter("nom", nom)
                .getResultList();
    }

    // Version corrigée du secret (pour après correction)
    @Value("${app.secret:default-secret}")
    private String appSecret;

    @GetMapping("/secret-safe")
    public String getSecretSecurise() {
        return appSecret;
    }
}
