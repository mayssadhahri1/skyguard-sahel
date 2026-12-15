package org.example.missionservice.entities;

import jakarta.persistence.*;
import lombok.*;
import org.example.missionservice.model.Drone;
import org.example.missionservice.model.Pilote;

import java.time.LocalDateTime;

@Entity
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Mission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private TypeMission typeMission;

    @ManyToOne                       // vraie clé étrangère : Zone est dans la même base
    private Zone zone;

    private double distanceKm;
    private String equipement;
    private double poidsEquipementKg;
    private double ventPrevuKmh;
    private LocalDateTime dateMission;
    private Double dureeReelleH;     // rempli à la fin de la mission (null avant)

    private Integer scoreRisque;     // 0 à 100
    @Enumerated(EnumType.STRING)
    private NiveauRisque niveauRisque;

    @Enumerated(EnumType.STRING)
    private StatutMission statut;
    private String motif;            // raison d'un refus ou message du fallback

    // Ids seulement : drone et pilote sont dans d'AUTRES bases (autres microservices)
    private Long droneId;
    private Long piloteId;

    @Transient                       // PAS une colonne : rempli par OpenFeign
    private Drone drone;

    @Transient
    private Pilote pilote;
}