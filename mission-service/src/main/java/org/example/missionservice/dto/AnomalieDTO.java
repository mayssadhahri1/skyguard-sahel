package org.example.missionservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.example.missionservice.entities.Gravite;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class AnomalieDTO {

    @Schema(accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @NotBlank(message = "La description est obligatoire")
    private String description;

    @NotBlank(message = "La localisation est obligatoire")
    private String localisation;

    @NotNull(message = "La gravité est obligatoire")
    private Gravite gravite;

    @Schema(accessMode = Schema.AccessMode.READ_ONLY)
    private Boolean traitee;

    @Schema(accessMode = Schema.AccessMode.READ_ONLY)
    private Long missionId;
}