package com.tp.service.impl;

import com.tp.service.NotificationService;
import org.springframework.stereotype.Service;

/**
 * Implémentation simple de NotificationService pour le démarrage de l'application
 */
@Service
public class NotificationServiceImpl implements NotificationService {

    @Override
    public void envoyerEmail(String email, String message) {
        // Implémentation simple pour le démonstration
        System.out.println("Email envoyé à " + email + ": " + message);
    }
}
