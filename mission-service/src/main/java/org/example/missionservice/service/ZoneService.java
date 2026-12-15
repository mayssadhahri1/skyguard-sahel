package org.example.missionservice.service;

import lombok.RequiredArgsConstructor;
import org.example.missionservice.dto.ZoneDTO;
import org.example.missionservice.entities.Zone;
import org.example.missionservice.exception.OperationImpossibleException;
import org.example.missionservice.exception.ResourceNotFoundException;
import org.example.missionservice.mapper.MissionMapper;
import org.example.missionservice.repository.MissionRepository;
import org.example.missionservice.repository.ZoneRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ZoneService {

    private final ZoneRepository zoneRepository;
    private final MissionRepository missionRepository;
    private final MissionMapper mapper;

    public List<ZoneDTO> findAll() {
        return zoneRepository.findAll().stream().map(mapper::toDto).toList();
    }

    public ZoneDTO findById(Long id) {
        return mapper.toDto(getZone(id));
    }

    public ZoneDTO create(ZoneDTO dto) {
        return mapper.toDto(zoneRepository.save(mapper.toEntity(dto)));
    }

    public ZoneDTO update(Long id, ZoneDTO dto) {
        Zone z = getZone(id);
        z.setNom(dto.getNom());
        z.setVille(dto.getVille());
        z.setTypeZone(dto.getTypeZone());
        return mapper.toDto(zoneRepository.save(z));
    }

    public void delete(Long id) {
        Zone z = getZone(id);
        if (missionRepository.existsByZoneId(id)) {
            throw new OperationImpossibleException("Zone utilisée par des missions : suppression impossible");
        }
        zoneRepository.delete(z);
    }

    public Zone getZone(Long id) {
        return zoneRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Zone introuvable avec l'id " + id));
    }
}