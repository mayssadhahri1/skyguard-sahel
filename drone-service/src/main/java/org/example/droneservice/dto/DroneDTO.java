package org.example.droneservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.droneservice.entities.EtatDrone;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DroneDTO {

    // ===== Rempli par MySQL =====
    @Schema(accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    // ===== Rempli par le CLIENT (ADMIN) =====
    @NotBlank(message = "La référence est obligatoire")
    private String reference;

    @NotBlank(message = "Le modèle est obligatoire")
    private String modele;

    @NotNull(message = "L'autonomie est obligatoire")
    @Positive(message = "L'autonomie doit être positive")
    private Double autonomieKm;

    @NotNull(message = "La charge utile est obligatoire")
    @Positive(message = "La charge utile doit être positive")
    private Double chargeUtileMaxKg;

    @NotNull(message = "Le vent max est obligatoire")
    @Positive(message = "Le vent max doit être positif")
    private Double ventMaxKmh;

    // ===== Rempli par le SERVICE (règles métier) =====
    @Schema(accessMode = Schema.AccessMode.READ_ONLY)
    private Double heuresVolTotal;

    @Schema(accessMode = Schema.AccessMode.READ_ONLY)
    private Double heuresDepuisRevision;

    @Schema(accessMode = Schema.AccessMode.READ_ONLY)
    private EtatDrone etat;
}