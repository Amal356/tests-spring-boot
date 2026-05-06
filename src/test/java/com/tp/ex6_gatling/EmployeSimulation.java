package com.tp.ex6_gatling;

import io.gatling.javaapi.core.*;
import io.gatling.javaapi.http.*;

import static io.gatling.javaapi.core.CoreDsl.*;
import static io.gatling.javaapi.http.HttpDsl.*;

/**
 * Exercice 6 — Tests de Performance avec Gatling
 * 
 * SLOs définis :
 * - Temps de réponse 95e percentile < 300ms
 * - Taux d'erreur < 1% 
 * - Charge cible : 30 utilisateurs simultanés
 */
public class EmployeSimulation extends Simulation {

    HttpProtocolBuilder httpConf = http
            .baseUrl("http://localhost:8080")
            .acceptHeader("application/json")
            .contentTypeHeader("application/json");

    ScenarioBuilder scenario = scenario("Consultation employés")
            // GET liste complète
            .exec(http("GET /api/employes")
                    .get("/api/employes")
                    .check(status().is(200)))
            .pause(1)
            // GET employé par ID
            .exec(http("GET /api/employes/1")
                    .get("/api/employes/1")
                    .check(status().is(200)));

    {
        setUp(
                scenario.injectOpen(
                        rampUsers(30).during(10) // Charge normale
                )
        ).protocols(httpConf)
        .assertions(
                global().responseTime().percentile(95).lt(300), // 95e percentile < 300ms
                global().successfulRequests().percent().gt(99.0) // Taux d'erreur < 1%
        );
    }
}
