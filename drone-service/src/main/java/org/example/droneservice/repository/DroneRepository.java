package org.example.droneservice.repository;

import org.example.droneservice.entities.Drone;
import org.example.droneservice.entities.EtatDrone;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DroneRepository extends JpaRepository<Drone, Long> {

    // Spring Data génère la requête : SELECT * FROM drone WHERE etat = ?
    List<Drone> findByEtat(EtatDrone etat);

    // SELECT COUNT(*) > 0 FROM drone WHERE reference = ?
    boolean existsByReference(String reference);
}