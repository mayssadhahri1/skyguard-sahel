package org.example.missionservice.repository;

import org.example.missionservice.entities.Anomalie;
import org.example.missionservice.entities.Gravite;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AnomalieRepository extends JpaRepository<Anomalie, Long> {

    List<Anomalie> findByGraviteAndTraiteeFalse(Gravite gravite);

    long countByGraviteAndTraiteeFalse(Gravite gravite);

    List<Anomalie> findByMissionId(Long missionId);
}