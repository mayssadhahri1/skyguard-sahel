package org.example.missionservice.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class Pilote {
    private Long id;
    private String nom;
    private String prenom;
    private String numeroLicence;
    private String typeLicence;
    private Double heuresVol;
    private Boolean disponible;
    private boolean degrade;
}