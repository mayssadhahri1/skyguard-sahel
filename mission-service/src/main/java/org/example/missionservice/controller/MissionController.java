package org.example.missionservice.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.missionservice.dto.AnomalieDTO;
import org.example.missionservice.dto.MissionDTO;
import org.example.missionservice.dto.MissionRequestDTO;
import org.example.missionservice.service.MissionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/missions")
@RequiredArgsConstructor
public class MissionController {

    private final MissionService service;

    // ===== USER + ADMIN (opérateur et responsable) =====

    @GetMapping
    public ResponseEntity<List<MissionDTO>> getAll() {
        return ResponseEntity.ok(service.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<MissionDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @GetMapping("/statistiques")
    public ResponseEntity<Map<String, Long>> statistiques() {
        return ResponseEntity.ok(service.statistiques());
    }

    // Création : 6 règles + score de risque
    @PostMapping
    public ResponseEntity<MissionDTO> creer(@Valid @RequestBody MissionRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.creer(dto));
    }

    @PutMapping("/{id}/demarrer")
    public ResponseEntity<MissionDTO> demarrer(@PathVariable Long id) {
        return ResponseEntity.ok(service.demarrer(id));
    }

    @PutMapping("/{id}/terminer")
    public ResponseEntity<MissionDTO> terminer(@PathVariable Long id, @RequestParam double duree) {
        return ResponseEntity.ok(service.terminer(id, duree));
    }

    // Rapport d'inspection
    @PostMapping("/{id}/anomalies")
    public ResponseEntity<AnomalieDTO> ajouterAnomalie(@PathVariable Long id,
                                                       @Valid @RequestBody AnomalieDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.ajouterAnomalie(id, dto));
    }

    @GetMapping("/{id}/anomalies")
    public ResponseEntity<List<AnomalieDTO>> anomaliesDeLaMission(@PathVariable Long id) {
        return ResponseEntity.ok(service.anomaliesDeLaMission(id));
    }

    // ===== ADMIN uniquement (responsable de flotte) =====

    @GetMapping("/a-valider")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<List<MissionDTO>> getAValider() {
        return ResponseEntity.ok(service.findAValider());
    }

    @PutMapping("/{id}/valider")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<MissionDTO> valider(@PathVariable Long id) {
        return ResponseEntity.ok(service.valider(id));
    }

    @PutMapping("/{id}/refuser")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<MissionDTO> refuser(@PathVariable Long id) {
        return ResponseEntity.ok(service.refuser(id));
    }

    @PutMapping("/{id}/annuler")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<MissionDTO> annuler(@PathVariable Long id) {
        return ResponseEntity.ok(service.annuler(id));
    }
}