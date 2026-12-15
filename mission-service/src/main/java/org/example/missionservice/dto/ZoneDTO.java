package org.example.missionservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.example.missionservice.entities.TypeZone;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class ZoneDTO {

    @Schema(accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @NotBlank(message = "Le nom de la zone est obligatoire")
    private String nom;

    private String ville;

    @NotNull(message = "Le type de zone est obligatoire")
    private TypeZone typeZone;
}