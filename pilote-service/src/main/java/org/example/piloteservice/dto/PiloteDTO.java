package org.example.piloteservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.piloteservice.entities.TypeLicence;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PiloteDTO {

    // ===== Rempli par MySQL =====
    @Schema(accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    // ===== Rempli par le CLIENT (ADMIN) =====
    @NotBlank(message = "Le nom est obligatoire")
    private String nom;

    @NotBlank(message = "Le prénom est obligatoire")
    private String prenom;

    @NotBlank(message = "Le numéro de licence est obligatoire")
    private String numeroLicence;

    @NotNull(message = "Le type de licence est obligatoire")
    private TypeLicence typeLicence;

    @NotNull(message = "Les heures de vol sont obligatoires")
    @PositiveOrZero(message = "Les heures de vol ne peuvent pas être négatives")
    private Double heuresVol;

    // ===== Rempli par le SERVICE =====
    @Schema(accessMode = Schema.AccessMode.READ_ONLY)
    private Boolean disponible;
}