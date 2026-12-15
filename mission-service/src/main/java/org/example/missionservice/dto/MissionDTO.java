package org.example.missionservice.dto;

import lombok.*;
import org.example.missionservice.entities.NiveauRisque;
import org.example.missionservice.entities.StatutMission;
import org.example.missionservice.entities.TypeMission;
import org.example.missionservice.entities.TypeZone;
import org.example.missionservice.model.Drone;
import org.example.missionservice.model.Pilote;

import java.time.LocalDateTime;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class MissionDTO {
    private Long id;
    private TypeMission typeMission;

    private Long zoneId;
    private String zoneNom;
    private TypeZone typeZone;

    private double distanceKm;
    private String equipement;
    private double poidsEquipementKg;
    private double ventPrevuKmh;
    private LocalDateTime dateMission;
    private Double dureeReelleH;

    // Calculés par le service
    private Integer scoreRisque;
    private NiveauRisque niveauRisque;
    private StatutMission statut;
    private String motif;

    private Long droneId;
    private Long piloteId;

    // Données agrégées par OpenFeign (champs @Transient de l'entité)
    private Drone drone;
    private Pilote pilote;
    private boolean modeDegrade;    // true = données partielles (fallback Resilience4j)
}