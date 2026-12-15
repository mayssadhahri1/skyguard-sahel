package org.example.droneservice;

import org.example.droneservice.entities.Drone;
import org.example.droneservice.entities.EtatDrone;
import org.example.droneservice.repository.DroneRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.util.List;

@SpringBootApplication
public class DroneServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(DroneServiceApplication.class, args);
    }

    // Jeu d'essai : 5 drones insérés au premier démarrage
    @Bean
    CommandLineRunner initDrones(DroneRepository repo) {
        return args -> {
            if (repo.count() > 0) return;
            repo.saveAll(List.of(
                    Drone.builder().reference("DJI-M300-01").modele("DJI Matrice 300 RTK")
                            .autonomieKm(45).chargeUtileMaxKg(2.7).ventMaxKmh(54)
                            .heuresVolTotal(120).heuresDepuisRevision(12).etat(EtatDrone.DISPONIBLE).build(),
                    Drone.builder().reference("PARROT-ANAFI-07").modele("Parrot Anafi USA")
                            .autonomieKm(32).chargeUtileMaxKg(0.5).ventMaxKmh(50)
                            .heuresVolTotal(80).heuresDepuisRevision(20).etat(EtatDrone.DISPONIBLE).build(),
                    Drone.builder().reference("DJI-MAVIC3E-03").modele("DJI Mavic 3 Enterprise")
                            .autonomieKm(30).chargeUtileMaxKg(0.2).ventMaxKmh(43)
                            .heuresVolTotal(210).heuresDepuisRevision(48).etat(EtatDrone.DISPONIBLE).build(),
                    Drone.builder().reference("DJI-AGRAS-04").modele("DJI Agras T40")
                            .autonomieKm(20).chargeUtileMaxKg(40).ventMaxKmh(36)
                            .heuresVolTotal(60).heuresDepuisRevision(5).etat(EtatDrone.DISPONIBLE).build(),
                    Drone.builder().reference("DJI-M300-05").modele("DJI Matrice 300 RTK")
                            .autonomieKm(45).chargeUtileMaxKg(2.7).ventMaxKmh(54)
                            .heuresVolTotal(300).heuresDepuisRevision(52).etat(EtatDrone.EN_MAINTENANCE).build()
            ));
            System.out.println(">>> 5 drones initialisés");
        };
    }
}