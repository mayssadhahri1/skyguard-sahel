package org.example.piloteservice.entities;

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
public class Pilote {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nom;
    private String prenom;

    @Column(unique = true, nullable = false)
    private String numeroLicence;        // ex : TN-DGAC-2024-0147

    @Enumerated(EnumType.STRING)
    private TypeLicence typeLicence;

    private double heuresVol;            // expérience : utilisée dans le score de risque
    private boolean disponible;          // false pendant une mission
}