package org.example.droneservice.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Drone {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String reference;            // ex : DJI-M300-01

    private String modele;
    private double autonomieKm;
    private double chargeUtileMaxKg;
    private double ventMaxKmh;
    private double heuresVolTotal;
    private double heuresDepuisRevision;

    @Enumerated(EnumType.STRING)         // stocke "DISPONIBLE" en base, pas 0
    private EtatDrone etat;
}