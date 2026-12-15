package org.example.droneservice.mapper;

import org.example.droneservice.dto.DroneDTO;
import org.example.droneservice.entities.Drone;
import org.springframework.stereotype.Component;

// Convertit l'entité JPA (base de données) en DTO (API) et inversement
@Component
public class DroneMapper {

    // Entité -> DTO : on renvoie TOUT au client (y compris état et heures)
    public DroneDTO toDto(Drone d) {
        return DroneDTO.builder()
                .id(d.getId())
                .reference(d.getReference())
                .modele(d.getModele())
                .autonomieKm(d.getAutonomieKm())
                .chargeUtileMaxKg(d.getChargeUtileMaxKg())
                .ventMaxKmh(d.getVentMaxKmh())
                .heuresVolTotal(d.getHeuresVolTotal())
                .heuresDepuisRevision(d.getHeuresDepuisRevision())
                .etat(d.getEtat())
                .build();
    }

    // DTO -> Entité : on ne prend QUE les champs autorisés au client.
    // id, état et heures sont décidés par le service, jamais par le client.
    public Drone toEntity(DroneDTO dto) {
        return Drone.builder()
                .reference(dto.getReference())
                .modele(dto.getModele())
                .autonomieKm(dto.getAutonomieKm())
                .chargeUtileMaxKg(dto.getChargeUtileMaxKg())
                .ventMaxKmh(dto.getVentMaxKmh())
                .build();
    }
}