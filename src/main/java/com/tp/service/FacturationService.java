package com.tp.service;

import com.tp.exception.EmployeNotFoundException;
import com.tp.model.Employe;
import com.tp.repository.EmployeRepository;
import org.springframework.stereotype.Service;

@Service
public class FacturationService {

    private final EmployeRepository clientRepository;
    private final NotificationService notificationService;

    public FacturationService(
            EmployeRepository clientRepository,
            NotificationService notificationService) {
        this.clientRepository = clientRepository;
        this.notificationService = notificationService;
    }

    public Employe genererFacture(Long clientId, double montant) {
        Employe client = clientRepository.findById(clientId)
                .orElseThrow(() -> new EmployeNotFoundException(
                        "Client introuvable : " + clientId));
        notificationService.envoyerEmail(
                client.getNom(),
                "Votre facture : " + montant + "€");
        return client;
    }
}