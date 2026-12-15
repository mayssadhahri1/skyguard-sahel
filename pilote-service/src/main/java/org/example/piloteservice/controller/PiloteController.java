package org.example.piloteservice.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.piloteservice.dto.PiloteDTO;
import org.example.piloteservice.entities.TypeLicence;
import org.example.piloteservice.service.PiloteService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/pilotes")
@RequiredArgsConstructor
public class PiloteController {

    private final PiloteService service;

    // ===== USER + ADMIN (tout utilisateur connecté) =====

    // 1. Lister tous les pilotes
    @GetMapping
    public ResponseEntity<List<PiloteDTO>> getAll() {
        return ResponseEntity.ok(service.findAll());
    }

    // 2. Voir un pilote
    @GetMapping("/{id}")
    public ResponseEntity<PiloteDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(service.findById(id));
    }

    // 3. Pilotes certifiés et disponibles pour un type de licence (utilisé aussi par l'agent IA)
    @GetMapping("/certifies")
    public ResponseEntity<List<PiloteDTO>> getCertifies(@RequestParam TypeLicence type) {
        return ResponseEntity.ok(service.findCertifies(type));
    }

    // 7. Changer la disponibilité (appelé par mission-service au démarrage d'une mission)
    @PutMapping("/{id}/disponibilite")
    public ResponseEntity<PiloteDTO> changerDisponibilite(@PathVariable Long id,
                                                          @RequestParam boolean disponible) {
        return ResponseEntity.ok(service.changerDisponibilite(id, disponible));
    }

    // 8. Ajouter des heures de vol (appelé par mission-service à la fin d'une mission)
    @PutMapping("/{id}/heures")
    public ResponseEntity<PiloteDTO> ajouterHeures(@PathVariable Long id, @RequestParam double duree) {
        return ResponseEntity.ok(service.ajouterHeures(id, duree));
    }

    // ===== ADMIN uniquement (responsable de flotte) =====

    // 4. Ajouter un pilote
    @PostMapping
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<PiloteDTO> create(@Valid @RequestBody PiloteDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(dto));   // 201
    }

    // 5. Modifier un pilote
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<PiloteDTO> update(@PathVariable Long id, @Valid @RequestBody PiloteDTO dto) {
        return ResponseEntity.ok(service.update(id, dto));
    }

    // 6. Supprimer un pilote
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();                                    // 204
    }
}