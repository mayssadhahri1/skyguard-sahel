package org.example.droneservice.service;

import lombok.RequiredArgsConstructor;
import org.example.droneservice.dto.DroneDTO;
import org.example.droneservice.entities.Drone;
import org.example.droneservice.entities.EtatDrone;
import org.example.droneservice.exception.DroneNotFoundException;
import org.example.droneservice.exception.OperationImpossibleException;
import org.example.droneservice.mapper.DroneMapper;
import org.example.droneservice.repository.DroneRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DroneService {

    // Au-delà de 50 h de vol depuis la dernière révision, le drone part en maintenance
    public static final double SEUIL_REVISION_H = 50;

    private final DroneRepository repository;
    private final DroneMapper mapper;

    // 1. Lister tous les drones
    public List<DroneDTO> findAll() {
        return repository.findAll().stream().map(mapper::toDto).toList();
    }

    // 2. Voir un drone
    public DroneDTO findById(Long id) {
        return mapper.toDto(getDrone(id));
    }

    // 3. Lister les drones disponibles
    public List<DroneDTO> findDisponibles() {
        return repository.findByEtat(EtatDrone.DISPONIBLE).stream().map(mapper::toDto).toList();
    }

    // 4. Ajouter un drone : le client donne les caractéristiques, le service fixe le reste
    public DroneDTO create(DroneDTO dto) {
        if (repository.existsByReference(dto.getReference())) {
            throw new OperationImpossibleException("Référence déjà utilisée : " + dto.getReference());
        }
        Drone d = mapper.toEntity(dto);
        d.setEtat(EtatDrone.DISPONIBLE);     // règle : un nouveau drone est disponible
        d.setHeuresVolTotal(0);              // règle : compteurs à zéro
        d.setHeuresDepuisRevision(0);
        return mapper.toDto(repository.save(d));
    }

    // 5. Modifier un drone : seulement les caractéristiques, jamais l'état ni les heures
    public DroneDTO update(Long id, DroneDTO dto) {
        Drone d = getDrone(id);
        if (!d.getReference().equals(dto.getReference())
                && repository.existsByReference(dto.getReference())) {
            throw new OperationImpossibleException("Référence déjà utilisée : " + dto.getReference());
        }
        d.setReference(dto.getReference());
        d.setModele(dto.getModele());
        d.setAutonomieKm(dto.getAutonomieKm());
        d.setChargeUtileMaxKg(dto.getChargeUtileMaxKg());
        d.setVentMaxKmh(dto.getVentMaxKmh());
        return mapper.toDto(repository.save(d));
    }

    // 6. Supprimer un drone
    public void delete(Long id) {
        Drone d = getDrone(id);
        if (d.getEtat() == EtatDrone.EN_MISSION) {
            throw new OperationImpossibleException("Impossible de supprimer un drone en mission");
        }
        repository.delete(d);
    }

    // 7. Changer l'état (appelé par mission-service via Feign)
    public DroneDTO changerEtat(Long id, EtatDrone etat) {
        Drone d = getDrone(id);
        if (etat == EtatDrone.DISPONIBLE && d.getHeuresDepuisRevision() >= SEUIL_REVISION_H) {
            throw new OperationImpossibleException("Drone à réviser avant remise en service");
        }
        d.setEtat(etat);
        return mapper.toDto(repository.save(d));
    }

    // 8. RÈGLE MÉTIER : ajouter des heures de vol + maintenance préventive automatique
    public DroneDTO ajouterHeures(Long id, double duree) {
        if (duree <= 0) {
            throw new OperationImpossibleException("La durée doit être positive");
        }
        Drone d = getDrone(id);
        d.setHeuresVolTotal(d.getHeuresVolTotal() + duree);
        d.setHeuresDepuisRevision(d.getHeuresDepuisRevision() + duree);
        d.setEtat(d.getHeuresDepuisRevision() >= SEUIL_REVISION_H
                ? EtatDrone.EN_MAINTENANCE
                : EtatDrone.DISPONIBLE);
        return mapper.toDto(repository.save(d));
    }

    // 9. Révision faite par l'ADMIN : compteur remis à zéro, drone de nouveau disponible
    public DroneDTO revision(Long id) {
        Drone d = getDrone(id);
        d.setHeuresDepuisRevision(0);
        d.setEtat(EtatDrone.DISPONIBLE);
        return mapper.toDto(repository.save(d));
    }

    // Méthode privée : cherche le drone ou lève une exception 404
    private Drone getDrone(Long id) {
        return repository.findById(id).orElseThrow(() -> new DroneNotFoundException(id));
    }
}