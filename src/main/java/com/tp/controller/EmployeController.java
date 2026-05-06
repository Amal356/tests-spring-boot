package com.tp.controller;

import com.tp.dto.EmployeDTO;
import com.tp.exception.EmployeNotFoundException;
import com.tp.model.Employe;
import com.tp.service.EmployeService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/employes")
public class EmployeController {

    private final EmployeService service;

    public EmployeController(EmployeService service) {
        this.service = service;
    }

    @GetMapping
    public List<Employe> listerTous() {
        return service.getProduits();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Employe> trouverParId(
            @PathVariable Long id) {
        try {
            return ResponseEntity.ok(service.trouverParId(id));
        } catch (EmployeNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping
    public ResponseEntity<Employe> creer(
            @Valid @RequestBody EmployeDTO dto) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(service.creer(dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(
            @PathVariable Long id) {
        try {
            service.supprimer(id);
            return ResponseEntity.noContent().build();
        } catch (EmployeNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }
}