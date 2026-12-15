package org.example.agentservice.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class Anomalie {
    private Long id;
    private String description;
    private String localisation;
    private String gravite;
    private Long missionId;
}