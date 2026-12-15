package org.example.piloteservice.service;

import lombok.RequiredArgsConstructor;
import org.example.piloteservice.dto.PiloteDTO;
import org.example.piloteservice.entities.Pilote;
import org.example.piloteservice.entities.TypeLicence;
import org.example.piloteservice.exception.OperationImpossibleException;
import org.example.piloteservice.exception.PiloteNotFoundException;
import org.example.piloteservice.mapper.PiloteMapper;
import org.example.piloteservice.repository.PiloteRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PiloteService {

    private final PiloteRepository repository;
    private final PiloteMapper mapper;

    // 1. Lister tous les pilotes
    public List<PiloteDTO> findAll() {
        return repository.findAll().stream().map(mapper::toDto).toList();
    }

    // 2. Voir un pilote
    public PiloteDTO findById(Long id) {
        return mapper.toDto(getPilote(id));
    }

    // 3. Pilotes certifiés ET disponibles pour un type de licence
    public List<PiloteDTO> findCertifies(TypeLicence typeLicence) {
        return repository.findByTypeLicenceAndDisponibleTrue(typeLicence)
                .stream().map(mapper::toDto).toList();
    }

    // 4. Ajouter un pilote
    public PiloteDTO create(PiloteDTO dto) {
        if (repository.existsByNumeroLicence(dto.getNumeroLicence())) {
            throw new OperationImpossibleException("Numéro de licence déjà utilisé : " + dto.getNumeroLicence());
        }
        Pilote p = mapper.toEntity(dto);
        p.setDisponible(true);               // règle : un nouveau pilote est disponible
        return mapper.toDto(repository.save(p));
    }

    // 5. Modifier un pilote (pas la disponibilité, gérée par les missions)
    public PiloteDTO update(Long id, PiloteDTO dto) {
        Pilote p = getPilote(id);
        if (!p.getNumeroLicence().equals(dto.getNumeroLicence())
                && repository.existsByNumeroLicence(dto.getNumeroLicence())) {
            throw new OperationImpossibleException("Numéro de licence déjà utilisé : " + dto.getNumeroLicence());
        }
        p.setNom(dto.getNom());
        p.setPrenom(dto.getPrenom());
        p.setNumeroLicence(dto.getNumeroLicence());
        p.setTypeLicence(dto.getTypeLicence());
        p.setHeuresVol(dto.getHeuresVol());
        return mapper.toDto(repository.save(p));
    }

    // 6. Supprimer un pilote
    public void delete(Long id) {
        Pilote p = getPilote(id);
        if (!p.isDisponible()) {
            throw new OperationImpossibleException("Impossible de supprimer un pilote en mission");
        }
        repository.delete(p);
    }

    // 7. Changer la disponibilité (appelé par mission-service via Feign)
    public PiloteDTO changerDisponibilite(Long id, boolean disponible) {
        Pilote p = getPilote(id);
        p.setDisponible(disponible);
        return mapper.toDto(repository.save(p));
    }

    // 8. Ajouter des heures de vol à la fin d'une mission (expérience du pilote)
    public PiloteDTO ajouterHeures(Long id, double duree) {
        if (duree <= 0) {
            throw new OperationImpossibleException("La durée doit être positive");
        }
        Pilote p = getPilote(id);
        p.setHeuresVol(p.getHeuresVol() + duree);
        p.setDisponible(true);               // la mission est finie : le pilote est libre
        return mapper.toDto(repository.save(p));
    }

    private Pilote getPilote(Long id) {
        return repository.findById(id).orElseThrow(() -> new PiloteNotFoundException(id));
    }
}