package org.example.piloteservice.mapper;

import org.example.piloteservice.dto.PiloteDTO;
import org.example.piloteservice.entities.Pilote;
import org.springframework.stereotype.Component;

// Convertit l'entité JPA (base de données) en DTO (API) et inversement
@Component
public class PiloteMapper {

    // Entité -> DTO : on renvoie tout au client
    public PiloteDTO toDto(Pilote p) {
        return PiloteDTO.builder()
                .id(p.getId())
                .nom(p.getNom())
                .prenom(p.getPrenom())
                .numeroLicence(p.getNumeroLicence())
                .typeLicence(p.getTypeLicence())
                .heuresVol(p.getHeuresVol())
                .disponible(p.isDisponible())
                .build();
    }

    // DTO -> Entité : seulement les champs autorisés au client
    // (id et disponibilité sont décidés par le service)
    public Pilote toEntity(PiloteDTO dto) {
        return Pilote.builder()
                .nom(dto.getNom())
                .prenom(dto.getPrenom())
                .numeroLicence(dto.getNumeroLicence())
                .typeLicence(dto.getTypeLicence())
                .heuresVol(dto.getHeuresVol())
                .build();
    }
}