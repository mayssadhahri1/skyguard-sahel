package org.example.missionservice.controller;

import lombok.RequiredArgsConstructor;
import org.example.missionservice.dto.AnomalieDTO;
import org.example.missionservice.service.MissionService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/anomalies")
@RequiredArgsConstructor
public class AnomalieController {

    private final MissionService service;

    // USER + ADMIN : anomalies critiques non traitées (tableau de bord + agent IA)
    @GetMapping("/critiques")
    public ResponseEntity<List<AnomalieDTO>> critiques() {
        return ResponseEntity.ok(service.anomaliesCritiques());
    }

    // ADMIN uniquement : marquer une anomalie comme traitée
    @PutMapping("/{id}/traiter")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<AnomalieDTO> traiter(@PathVariable Long id) {
        return ResponseEntity.ok(service.traiterAnomalie(id));
    }
}