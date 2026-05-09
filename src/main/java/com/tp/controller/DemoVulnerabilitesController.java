package com.tp.controller;

import jakarta.persistence.EntityManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Exercice 7 — Démonstration SAST avec SpotBugs + Find Security Bugs
 *
 * Cette classe contient intentionnellement deux failles détectées par SpotBugs,
 * puis leurs corrections pour montrer le cycle complet détection → correction.
 *
 * Faille 1 : Injection SQL (SQL_INJECTION_JPA)
 *   → Concaténation directe de paramètre utilisateur dans une requête JPQL
 *   → Correction : requête paramétrée avec setParameter()
 *
 * Faille 2 : Secret en dur (HARD_CODE_PASSWORD)
 *   → Constante statique contenant un secret visible dans le code source
 *   → Correction : variable d'environnement via @Value
 */
@RestController
@RequestMapping("/demo")
public class DemoVulnerabilitesController {

    @Autowired
    private EntityManager em;

    // ──────────────────────────────────────────────────────────────────────────
    // FAILLE 1 — Injection SQL (version vulnérable — pour démo SpotBugs)
    // ──────────────────────────────────────────────────────────────────────────

    /**
     * @deprecated Vulnérable à l'injection SQL. Utiliser /demo/search-safe
     */
    @GetMapping("/search")
    public List rechercher(@RequestParam String nom) {
        // VULNERABLE : concaténation directe → SpotBugs détecte SQL_INJECTION_JPA
        return em.createQuery(
                "SELECT e FROM Employe e WHERE e.nom = '" + nom + "'",
                com.tp.model.Employe.class)
                .getResultList();
    }

    // ──────────────────────────────────────────────────────────────────────────
    // CORRECTION 1 — Requête paramétrée (version sécurisée)
    // ──────────────────────────────────────────────────────────────────────────

    @GetMapping("/search-safe")
    public List rechercherSecurise(@RequestParam String nom) {
        // CORRIGÉ : paramètre nommé → aucune injection possible
        return em.createQuery(
                "SELECT e FROM Employe e WHERE e.nom = :nom",
                com.tp.model.Employe.class)
                .setParameter("nom", nom)
                .getResultList();
    }

    // ──────────────────────────────────────────────────────────────────────────
    // FAILLE 2 — Secret en dur (version vulnérable — pour démo SpotBugs)
    // ──────────────────────────────────────────────────────────────────────────

    // VULNERABLE : constante statique visible dans le code → HARD_CODE_PASSWORD
    private static final String API_SECRET = "MonSecretSuperConfidentiel123!";

    /**
     * @deprecated Expose un secret en dur. Utiliser /demo/secret-safe
     */
    @GetMapping("/secret")
    public String getSecret() {
        return API_SECRET;
    }

    // ──────────────────────────────────────────────────────────────────────────
    // CORRECTION 2 — Variable d'environnement via @Value (version sécurisée)
    // ──────────────────────────────────────────────────────────────────────────

    // CORRIGÉ : valeur lue depuis la variable d'environnement APP_SECRET
    // Définie dans application.properties : app.secret=${APP_SECRET:valeur-par-defaut}
    @Value("${app.secret:secret-par-defaut-pour-demo}")
    private String appSecret;

    @GetMapping("/secret-safe")
    public String getSecretSecurise() {
        return appSecret;
    }
}
