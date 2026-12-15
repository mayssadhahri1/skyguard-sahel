package org.example.agentservice.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class Drone {
    private Long id;
    private String reference;
    private String modele;
    private Double autonomieKm;
    private Double chargeUtileMaxKg;
    private Double ventMaxKmh;
    private Double heuresDepuisRevision;
    private String etat;
}