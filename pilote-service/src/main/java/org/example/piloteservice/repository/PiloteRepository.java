package org.example.piloteservice.repository;

import org.example.piloteservice.entities.Pilote;
import org.example.piloteservice.entities.TypeLicence;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PiloteRepository extends JpaRepository<Pilote, Long> {

    // SELECT * FROM pilote WHERE type_licence = ? AND disponible = true
    List<Pilote> findByTypeLicenceAndDisponibleTrue(TypeLicence typeLicence);

    boolean existsByNumeroLicence(String numeroLicence);
}