package org.example.droneservice.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.droneservice.dto.DroneDTO;
import org.example.droneservice.entities.EtatDrone;
import org.example.droneservice.service.DroneService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/drones")
@RequiredArgsConstructor
public class DroneControlle {

    private final DroneService service;

    // ===== USER + ADMIN (tout utilisateur connecté) =====

    @GetMapping
    public ResponseEntity<List<DroneDTO>> getAll() {
        return ResponseEntity.ok(service.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<DroneDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @GetMapping("/disponibles")
    public ResponseEntity<List<DroneDTO>> getDisponibles() {
        return ResponseEntity.ok(service.findDisponibles());
    }

    // Appelé par mission-service quand un opérateur démarre une mission
    @PutMapping("/{id}/etat")
    public ResponseEntity<DroneDTO> changerEtat(@PathVariable Long id, @RequestParam EtatDrone etat) {
        return ResponseEntity.ok(service.changerEtat(id, etat));
    }

    // Appelé par mission-service quand un opérateur termine une mission
    @PutMapping("/{id}/heures")
    public ResponseEntity<DroneDTO> ajouterHeures(@PathVariable Long id, @RequestParam double duree) {
        return ResponseEntity.ok(service.ajouterHeures(id, duree));
    }

    // ===== ADMIN uniquement (responsable de flotte) =====

    @PostMapping
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<DroneDTO> create(@Valid @RequestBody DroneDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(dto));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<DroneDTO> update(@PathVariable Long id, @Valid @RequestBody DroneDTO dto) {
        return ResponseEntity.ok(service.update(id, dto));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/revision")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<DroneDTO> revision(@PathVariable Long id) {
        return ResponseEntity.ok(service.revision(id));
    }
}