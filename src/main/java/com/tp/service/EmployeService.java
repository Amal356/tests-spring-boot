package com.tp.service;

import com.tp.dto.EmployeDTO;
import com.tp.exception.EmployeNotFoundException;
import com.tp.model.Employe;
import com.tp.repository.EmployeRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EmployeService {

    private final EmployeRepository repository;

    public EmployeService(EmployeRepository repository) {
        this.repository = repository;
    }

    public List<Employe> getProduits() {
        return repository.findAll();
    }

    public Employe trouverParId(Long id) {
        return repository.findById(id)
                .orElseThrow(() ->
                        new EmployeNotFoundException(
                                "Employé introuvable : " + id));
    }

    public Employe creer(EmployeDTO dto) {
        Employe e = new Employe();
        e.setNom(dto.getNom());
        e.setDepartement(dto.getDepartement());
        e.setSalaire(dto.getSalaire());
        return repository.save(e);
    }

    public void supprimer(Long id) {
        trouverParId(id);
        repository.deleteById(id);
    }
}