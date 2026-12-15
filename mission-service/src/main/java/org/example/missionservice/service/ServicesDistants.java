package org.example.missionservice.service;

import feign.FeignException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import org.example.missionservice.exception.ResourceNotFoundException;
import org.example.missionservice.exception.ServiceIndisponibleException;
import org.example.missionservice.feign.DroneFeignClient;
import org.example.missionservice.feign.PiloteFeignClient;
import org.example.missionservice.model.Drone;
import org.example.missionservice.model.Pilote;
import org.springframework.stereotype.Component;

// Tous les appels Feign, protégés par un circuit breaker Resilience4j
@Component
@RequiredArgsConstructor
public class ServicesDistants {

    private final DroneFeignClient droneClient;
    private final PiloteFeignClient piloteClient;

    // =========================== DRONE ===========================

    @CircuitBreaker(name = "droneService", fallbackMethod = "getDroneFallback")
    public Drone getDrone(Long id) {
        try {
            return droneClient.getDrone(id);
        } catch (FeignException.NotFound e) {
            throw new ResourceNotFoundException("Drone introuvable avec l'id " + id);
        }
    }

    // FALLBACK : mêmes paramètres + Throwable, même type de retour
    public Drone getDroneFallback(Long id, Throwable t) {
        System.out.println(">>> FALLBACK DRONE, cause : " + t);                    // [DIAG]
        if (t instanceof ResourceNotFoundException rnf) throw rnf;   // un 404 n'est pas une panne
        Drone d = new Drone();
        d.setId(id);
        d.setReference("INDISPONIBLE");
        d.setModele("Service drones indisponible (" + t.getClass().getSimpleName() + ")");   // [DIAG]
        d.setEtat("INCONNU");
        d.setDegrade(true);
        return d;
    }

    @CircuitBreaker(name = "droneService", fallbackMethod = "changerEtatDroneFallback")
    public void changerEtatDrone(Long id, String etat) {
        droneClient.changerEtat(id, etat);
    }

    public void changerEtatDroneFallback(Long id, String etat, Throwable t) {
        System.out.println(">>> FALLBACK ETAT DRONE, cause : " + t);               // [DIAG]
        throw new ServiceIndisponibleException("drone-service indisponible : réessayez plus tard");
    }

    @CircuitBreaker(name = "droneService", fallbackMethod = "ajouterHeuresDroneFallback")
    public void ajouterHeuresDrone(Long id, double duree) {
        droneClient.ajouterHeures(id, duree);
    }

    public void ajouterHeuresDroneFallback(Long id, double duree, Throwable t) {
        System.out.println(">>> FALLBACK HEURES DRONE, cause : " + t);             // [DIAG]
        throw new ServiceIndisponibleException("drone-service indisponible : réessayez plus tard");
    }

    // =========================== PILOTE ===========================

    @CircuitBreaker(name = "piloteService", fallbackMethod = "getPiloteFallback")
    public Pilote getPilote(Long id) {
        try {
            return piloteClient.getPilote(id);
        } catch (FeignException.NotFound e) {
            throw new ResourceNotFoundException("Pilote introuvable avec l'id " + id);
        }
    }

    public Pilote getPiloteFallback(Long id, Throwable t) {
        System.out.println(">>> FALLBACK PILOTE, cause : " + t);                   // [DIAG]
        if (t instanceof ResourceNotFoundException rnf) throw rnf;
        Pilote p = new Pilote();
        p.setId(id);
        p.setNom("INDISPONIBLE");
        p.setPrenom("Service pilotes indisponible (" + t.getClass().getSimpleName() + ")");  // [DIAG]
        p.setDegrade(true);
        return p;
    }

    @CircuitBreaker(name = "piloteService", fallbackMethod = "changerDisponibilitePiloteFallback")
    public void changerDisponibilitePilote(Long id, boolean disponible) {
        piloteClient.changerDisponibilite(id, disponible);
    }

    public void changerDisponibilitePiloteFallback(Long id, boolean disponible, Throwable t) {
        Throwable racine = t;
        while (racine.getCause() != null) racine = racine.getCause();
        System.out.println(">>> FALLBACK DRONE, cause racine : " + racine);        throw new ServiceIndisponibleException("pilote-service indisponible : réessayez plus tard");
    }

    @CircuitBreaker(name = "piloteService", fallbackMethod = "ajouterHeuresPiloteFallback")
    public void ajouterHeuresPilote(Long id, double duree) {
        piloteClient.ajouterHeures(id, duree);
    }

    public void ajouterHeuresPiloteFallback(Long id, double duree, Throwable t) {
        System.out.println(">>> FALLBACK HEURES PILOTE, cause : " + t);            // [DIAG]
        throw new ServiceIndisponibleException("pilote-service indisponible : réessayez plus tard");
    }
}