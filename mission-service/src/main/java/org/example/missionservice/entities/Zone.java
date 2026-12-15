package org.example.missionservice.entities;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "zone_vol")        // "zone" peut poser problème en SQL : on renomme la table
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Zone {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nom;              // ex : Aéroport Enfidha
    private String ville;

    @Enumerated(EnumType.STRING)
    private TypeZone typeZone;
}