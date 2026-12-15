package org.example.missionservice.repository;

import org.example.missionservice.entities.Mission;
import org.example.missionservice.entities.StatutMission;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface MissionRepository extends JpaRepository<Mission, Long> {

    List<Mission> findByStatut(StatutMission statut);

    long countByStatut(StatutMission statut);

    boolean existsByZoneId(Long zoneId);

    // Tableau de bord : missions dont la date est entre minuit aujourd'hui et minuit demain
    long countByDateMissionBetween(LocalDateTime debut, LocalDateTime fin);
}