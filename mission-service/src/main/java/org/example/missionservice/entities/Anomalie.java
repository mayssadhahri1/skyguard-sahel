package org.example.missionservice.entities;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Anomalie {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String description;      // ex : Isolateur cassé
    private String localisation;     // ex : Pylône n°47

    @Enumerated(EnumType.STRING)
    private Gravite gravite;

    private boolean traitee;

    @ManyToOne                       // vraie clé étrangère vers mission
    private Mission mission;
}