package org.example.missionservice.dto;

import jakarta.validation.constraints.*;
import lombok.*;
import org.example.missionservice.entities.TypeMission;

import java.time.LocalDateTime;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class MissionRequestDTO {

    @NotNull(message = "Le type de mission est obligatoire")
    private TypeMission typeMission;

    @NotNull(message = "La zone est obligatoire")
    private Long zoneId;

    @NotNull(message = "Le drone est obligatoire")
    private Long droneId;

    @NotNull(message = "Le pilote est obligatoire")
    private Long piloteId;

    @NotNull(message = "La distance est obligatoire")
    @Positive(message = "La distance doit être positive")
    private Double distanceKm;

    @NotBlank(message = "L'équipement est obligatoire")
    private String equipement;

    @NotNull(message = "Le poids de l'équipement est obligatoire")
    @PositiveOrZero(message = "Le poids ne peut pas être négatif")
    private Double poidsEquipementKg;

    @NotNull(message = "Le vent prévu est obligatoire")
    @PositiveOrZero(message = "Le vent ne peut pas être négatif")
    private Double ventPrevuKmh;

    @NotNull(message = "La date de la mission est obligatoire")
    private LocalDateTime dateMission;
}