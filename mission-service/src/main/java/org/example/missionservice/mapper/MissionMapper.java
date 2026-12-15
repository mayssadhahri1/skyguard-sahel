package org.example.missionservice.mapper;

import org.example.missionservice.dto.AnomalieDTO;
import org.example.missionservice.dto.MissionDTO;
import org.example.missionservice.dto.MissionRequestDTO;
import org.example.missionservice.dto.ZoneDTO;
import org.example.missionservice.entities.Anomalie;
import org.example.missionservice.entities.Mission;
import org.example.missionservice.entities.Zone;
import org.springframework.stereotype.Component;

@Component
public class MissionMapper {

    // ===================== ZONE =====================
    public ZoneDTO toDto(Zone z) {
        return ZoneDTO.builder()
                .id(z.getId()).nom(z.getNom()).ville(z.getVille()).typeZone(z.getTypeZone())
                .build();
    }

    public Zone toEntity(ZoneDTO dto) {
        return Zone.builder()
                .nom(dto.getNom()).ville(dto.getVille()).typeZone(dto.getTypeZone())
                .build();
    }

    // ===================== MISSION =====================
    // Entité -> DTO (inclut le drone et le pilote @Transient remplis par Feign)
    public MissionDTO toDto(Mission m) {
        return MissionDTO.builder()
                .id(m.getId())
                .typeMission(m.getTypeMission())
                .zoneId(m.getZone() != null ? m.getZone().getId() : null)
                .zoneNom(m.getZone() != null ? m.getZone().getNom() : null)
                .typeZone(m.getZone() != null ? m.getZone().getTypeZone() : null)
                .distanceKm(m.getDistanceKm())
                .equipement(m.getEquipement())
                .poidsEquipementKg(m.getPoidsEquipementKg())
                .ventPrevuKmh(m.getVentPrevuKmh())
                .dateMission(m.getDateMission())
                .dureeReelleH(m.getDureeReelleH())
                .scoreRisque(m.getScoreRisque())
                .niveauRisque(m.getNiveauRisque())
                .statut(m.getStatut())
                .motif(m.getMotif())
                .droneId(m.getDroneId())
                .piloteId(m.getPiloteId())
                .drone(m.getDrone())
                .pilote(m.getPilote())
                .modeDegrade((m.getDrone() != null && m.getDrone().isDegrade())
                        || (m.getPilote() != null && m.getPilote().isDegrade()))
                .build();
    }

    // Requête client -> Entité (la zone, le score et le statut sont fixés par le service)
    public Mission toEntity(MissionRequestDTO dto) {
        return Mission.builder()
                .typeMission(dto.getTypeMission())
                .droneId(dto.getDroneId())
                .piloteId(dto.getPiloteId())
                .distanceKm(dto.getDistanceKm())
                .equipement(dto.getEquipement())
                .poidsEquipementKg(dto.getPoidsEquipementKg())
                .ventPrevuKmh(dto.getVentPrevuKmh())
                .dateMission(dto.getDateMission())
                .build();
    }

    // ===================== ANOMALIE =====================
    public AnomalieDTO toDto(Anomalie a) {
        return AnomalieDTO.builder()
                .id(a.getId())
                .description(a.getDescription())
                .localisation(a.getLocalisation())
                .gravite(a.getGravite())
                .traitee(a.isTraitee())
                .missionId(a.getMission() != null ? a.getMission().getId() : null)
                .build();
    }

    public Anomalie toEntity(AnomalieDTO dto) {
        return Anomalie.builder()
                .description(dto.getDescription())
                .localisation(dto.getLocalisation())
                .gravite(dto.getGravite())
                .build();
    }
}