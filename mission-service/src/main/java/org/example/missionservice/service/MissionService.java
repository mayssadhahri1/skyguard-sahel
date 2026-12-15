package org.example.missionservice.service;

import lombok.RequiredArgsConstructor;
import org.example.missionservice.dto.AnomalieDTO;
import org.example.missionservice.dto.MissionDTO;
import org.example.missionservice.dto.MissionRequestDTO;
import org.example.missionservice.entities.*;
import org.example.missionservice.exception.OperationImpossibleException;
import org.example.missionservice.exception.ResourceNotFoundException;
import org.example.missionservice.exception.ServiceIndisponibleException;
import org.example.missionservice.mapper.MissionMapper;
import org.example.missionservice.model.Drone;
import org.example.missionservice.model.Pilote;
import org.example.missionservice.repository.AnomalieRepository;
import org.example.missionservice.repository.MissionRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class MissionService {

    public static final double SEUIL_REVISION_H = 50;

    private final MissionRepository missionRepository;
    private final AnomalieRepository anomalieRepository;
    private final ZoneService zoneService;
    private final ServicesDistants distants;
    private final RisqueCalculator risqueCalculator;
    private final MissionMapper mapper;

    // =========================================================
    // CRÉATION D'UNE MISSION : 6 règles + score de risque
    // =========================================================
    public MissionDTO creer(MissionRequestDTO dto) {
        Zone zone = zoneService.getZone(dto.getZoneId());
        Drone drone = distants.getDrone(dto.getDroneId());       // OpenFeign + circuit breaker
        Pilote pilote = distants.getPilote(dto.getPiloteId());   // OpenFeign + circuit breaker

        Mission m = mapper.toEntity(dto);
        m.setZone(zone);

        // MODE DÉGRADÉ : un service est en panne, on ne peut pas vérifier les règles
        if (drone.isDegrade() || pilote.isDegrade()) {
            m.setStatut(StatutMission.EN_ATTENTE_VALIDATION);
            m.setMotif(drone.isDegrade()
                    ? "Service drones indisponible : vérification à refaire"
                    : "Service pilotes indisponible : vérification à refaire");
            Mission saved = missionRepository.save(m);
            saved.setDrone(drone);
            saved.setPilote(pilote);
            return mapper.toDto(saved);
        }

        String motifRefus = verifierRegles(m, drone, pilote, zone);

        if (motifRefus != null) {
            // Une règle bloquante n'est pas respectée
            m.setStatut(StatutMission.REFUSEE);
            m.setMotif(motifRefus);
        } else {
            // Toutes les règles passent : calcul du score de risque
            int score = risqueCalculator.calculerScore(drone, pilote,
                    m.getDistanceKm(), m.getPoidsEquipementKg(), m.getVentPrevuKmh());
            NiveauRisque niveau = risqueCalculator.niveau(score);
            m.setScoreRisque(score);
            m.setNiveauRisque(niveau);

            if (zone.getTypeZone() == TypeZone.AUTORISATION_REQUISE) {
                m.setStatut(StatutMission.EN_ATTENTE_VALIDATION);
                m.setMotif("Zone soumise à autorisation : validation ADMIN requise");
            } else if (niveau == NiveauRisque.ELEVE) {
                m.setStatut(StatutMission.EN_ATTENTE_VALIDATION);
                m.setMotif("Risque élevé (" + score + "/100) : validation ADMIN requise");
            } else {
                m.setStatut(StatutMission.PLANIFIEE);
                m.setMotif(niveau == NiveauRisque.MOYEN ? "Risque moyen : vigilance recommandée" : null);
            }
        }

        Mission saved = missionRepository.save(m);
        saved.setDrone(drone);       // champs @Transient pour la réponse
        saved.setPilote(pilote);
        return mapper.toDto(saved);
    }

    // Les 6 règles bloquantes. Renvoie le motif du refus, ou null si tout est OK.
    private String verifierRegles(Mission m, Drone d, Pilote p, Zone zone) {
        // R1 - Disponibilité
        if ("EN_MISSION".equals(d.getEtat()))
            return "Drone déjà en mission";
        if (!Boolean.TRUE.equals(p.getDisponible()))
            return "Pilote indisponible";

        // R2 - Maintenance
        if ("EN_MAINTENANCE".equals(d.getEtat()) || d.getHeuresDepuisRevision() >= SEUIL_REVISION_H)
            return "Drone à réviser (maintenance)";

        // R3 - Licence adaptée au type de mission
        String licenceRequise = licenceRequise(m.getTypeMission());
        if (!licenceRequise.equals(p.getTypeLicence()))
            return "Licence non adaptée : " + licenceRequise + " requise";

        // R4 - Zone interdite
        if (zone.getTypeZone() == TypeZone.INTERDITE)
            return "Zone interdite de vol : " + zone.getNom();

        // R5 - Autonomie (aller-retour + 20 % de marge)
        double necessaire = 2 * m.getDistanceKm() * RisqueCalculator.MARGE_SECURITE;
        if (necessaire > d.getAutonomieKm())
            return String.format("Autonomie insuffisante : %.1f km nécessaires pour %.1f km",
                    necessaire, d.getAutonomieKm());

        // R6 - Charge et vent
        if (m.getPoidsEquipementKg() > d.getChargeUtileMaxKg())
            return String.format("Surcharge : %.1f kg pour %.1f kg max",
                    m.getPoidsEquipementKg(), d.getChargeUtileMaxKg());
        if (m.getVentPrevuKmh() > d.getVentMaxKmh())
            return String.format("Vent trop fort : %.0f km/h pour %.0f km/h max",
                    m.getVentPrevuKmh(), d.getVentMaxKmh());

        return null;   // toutes les règles sont respectées
    }

    private String licenceRequise(TypeMission type) {
        return switch (type) {
            case INSPECTION_LIGNE, INSPECTION_SOLAIRE -> "INSPECTION";
            case SURVEILLANCE_AGRICOLE -> "AGRICOLE";
            case CARTOGRAPHIE -> "CARTOGRAPHIE";
        };
    }

    // =========================================================
    // CONSULTATION (avec drone et pilote agrégés par Feign)
    // =========================================================
    public List<MissionDTO> findAll() {
        return missionRepository.findAll().stream()
                .map(this::enrichir).map(mapper::toDto).toList();
    }

    public MissionDTO findById(Long id) {
        return mapper.toDto(enrichir(getMission(id)));
    }

    public List<MissionDTO> findAValider() {
        return missionRepository.findByStatut(StatutMission.EN_ATTENTE_VALIDATION).stream()
                .map(this::enrichir).map(mapper::toDto).toList();
    }

    // Remplit les champs @Transient (comme dans le commande-server du TP)
    // Si un service est en panne, le fallback renvoie un objet "degrade" : pas de plantage
    private Mission enrichir(Mission m) {
        try {
            m.setDrone(distants.getDrone(m.getDroneId()));
        } catch (ResourceNotFoundException e) {
            m.setDrone(null);          // drone supprimé entre-temps
        }
        try {
            m.setPilote(distants.getPilote(m.getPiloteId()));
        } catch (ResourceNotFoundException e) {
            m.setPilote(null);
        }
        return m;
    }

    // =========================================================
    // CYCLE DE VIE
    // =========================================================
    public MissionDTO demarrer(Long id) {
        Mission m = getMission(id);
        if (m.getStatut() != StatutMission.PLANIFIEE)
            throw new OperationImpossibleException("Seule une mission PLANIFIEE peut démarrer");

        // On revérifie au moment du départ (le drone a pu partir sur une autre mission)
        Drone d = distants.getDrone(m.getDroneId());
        Pilote p = distants.getPilote(m.getPiloteId());

        // Impossible de démarrer si un service est en panne
        if (d.isDegrade() || p.isDegrade())
            throw new ServiceIndisponibleException("Service indisponible : démarrage impossible pour le moment");

        if (!"DISPONIBLE".equals(d.getEtat()))
            throw new OperationImpossibleException("Le drone n'est plus disponible");
        if (!Boolean.TRUE.equals(p.getDisponible()))
            throw new OperationImpossibleException("Le pilote n'est plus disponible");

        distants.changerEtatDrone(m.getDroneId(), "EN_MISSION");          // Feign
        distants.changerDisponibilitePilote(m.getPiloteId(), false);      // Feign
        m.setStatut(StatutMission.EN_COURS);
        return mapper.toDto(enrichir(missionRepository.save(m)));
    }

    public MissionDTO terminer(Long id, double dureeH) {
        Mission m = getMission(id);
        if (m.getStatut() != StatutMission.EN_COURS)
            throw new OperationImpossibleException("Seule une mission EN_COURS peut être terminée");
        if (dureeH <= 0)
            throw new OperationImpossibleException("La durée doit être positive");

        // Feign : drone-service applique la maintenance automatique (50 h)
        distants.ajouterHeuresDrone(m.getDroneId(), dureeH);
        // Feign : le pilote gagne de l'expérience et redevient disponible
        distants.ajouterHeuresPilote(m.getPiloteId(), dureeH);

        m.setDureeReelleH(dureeH);
        m.setStatut(StatutMission.TERMINEE);
        return mapper.toDto(enrichir(missionRepository.save(m)));
    }

    public MissionDTO valider(Long id) {
        Mission m = getMission(id);
        if (m.getStatut() != StatutMission.EN_ATTENTE_VALIDATION)
            throw new OperationImpossibleException("Cette mission n'est pas en attente de validation");
        m.setStatut(StatutMission.PLANIFIEE);
        m.setMotif("Validée par le responsable de flotte");
        return mapper.toDto(enrichir(missionRepository.save(m)));
    }

    public MissionDTO refuser(Long id) {
        Mission m = getMission(id);
        if (m.getStatut() != StatutMission.EN_ATTENTE_VALIDATION)
            throw new OperationImpossibleException("Cette mission n'est pas en attente de validation");
        m.setStatut(StatutMission.REFUSEE);
        m.setMotif("Refusée par le responsable de flotte");
        return mapper.toDto(enrichir(missionRepository.save(m)));
    }

    public MissionDTO annuler(Long id) {
        Mission m = getMission(id);
        if (m.getStatut() != StatutMission.PLANIFIEE && m.getStatut() != StatutMission.EN_ATTENTE_VALIDATION)
            throw new OperationImpossibleException("Seule une mission planifiée ou en attente peut être annulée");
        m.setStatut(StatutMission.ANNULEE);
        return mapper.toDto(enrichir(missionRepository.save(m)));
    }

    // =========================================================
    // ANOMALIES (rapport d'inspection)
    // =========================================================
    public AnomalieDTO ajouterAnomalie(Long missionId, AnomalieDTO dto) {
        Mission m = getMission(missionId);
        if (m.getStatut() != StatutMission.TERMINEE)
            throw new OperationImpossibleException("Le rapport se saisit sur une mission TERMINEE");
        Anomalie a = mapper.toEntity(dto);
        a.setMission(m);
        a.setTraitee(false);
        return mapper.toDto(anomalieRepository.save(a));
    }

    public List<AnomalieDTO> anomaliesDeLaMission(Long missionId) {
        getMission(missionId);
        return anomalieRepository.findByMissionId(missionId).stream().map(mapper::toDto).toList();
    }

    public List<AnomalieDTO> anomaliesCritiques() {
        return anomalieRepository.findByGraviteAndTraiteeFalse(Gravite.CRITIQUE)
                .stream().map(mapper::toDto).toList();
    }

    public AnomalieDTO traiterAnomalie(Long anomalieId) {
        Anomalie a = anomalieRepository.findById(anomalieId)
                .orElseThrow(() -> new ResourceNotFoundException("Anomalie introuvable avec l'id " + anomalieId));
        a.setTraitee(true);
        return mapper.toDto(anomalieRepository.save(a));
    }

    // =========================================================
    // TABLEAU DE BORD
    // =========================================================
    public Map<String, Long> statistiques() {
        LocalDate aujourdhui = LocalDate.now();
        LocalDateTime debut = aujourdhui.atStartOfDay();            // aujourd'hui 00:00
        LocalDateTime fin = aujourdhui.plusDays(1).atStartOfDay();  // demain 00:00

        Map<String, Long> stats = new LinkedHashMap<>();
        stats.put("missionsDuJour", missionRepository.countByDateMissionBetween(debut, fin));
        stats.put("missionsPlanifiees", missionRepository.countByStatut(StatutMission.PLANIFIEE));
        stats.put("missionsEnCours", missionRepository.countByStatut(StatutMission.EN_COURS));
        stats.put("missionsAValider", missionRepository.countByStatut(StatutMission.EN_ATTENTE_VALIDATION));
        stats.put("missionsTerminees", missionRepository.countByStatut(StatutMission.TERMINEE));
        stats.put("anomaliesCritiques", anomalieRepository.countByGraviteAndTraiteeFalse(Gravite.CRITIQUE));
        return stats;
    }

    private Mission getMission(Long id) {
        return missionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Mission introuvable avec l'id " + id));
    }
}