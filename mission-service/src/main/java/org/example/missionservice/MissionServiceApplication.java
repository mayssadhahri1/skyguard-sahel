package org.example.missionservice;

import org.example.missionservice.entities.TypeZone;
import org.example.missionservice.entities.Zone;
import org.example.missionservice.repository.ZoneRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;

import java.util.List;

@SpringBootApplication
@EnableFeignClients
public class MissionServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(MissionServiceApplication.class, args);
    }

    // Jeu d'essai : 6 zones de vol de la région du Sahel
    @Bean
    CommandLineRunner initZones(ZoneRepository repo) {
        return args -> {
            if (repo.count() > 0) return;
            repo.saveAll(List.of(
                    Zone.builder().nom("Ligne HT Sousse-Kairouan").ville("Sousse").typeZone(TypeZone.LIBRE).build(),
                    Zone.builder().nom("Parc solaire Monastir").ville("Monastir").typeZone(TypeZone.LIBRE).build(),
                    Zone.builder().nom("Oliveraie Msaken").ville("Msaken").typeZone(TypeZone.LIBRE).build(),
                    Zone.builder().nom("Aéroport Enfidha-Hammamet").ville("Enfidha").typeZone(TypeZone.INTERDITE).build(),
                    Zone.builder().nom("Aéroport Monastir Habib-Bourguiba").ville("Monastir").typeZone(TypeZone.INTERDITE).build(),
                    Zone.builder().nom("Port de Sousse").ville("Sousse").typeZone(TypeZone.AUTORISATION_REQUISE).build()
            ));
            System.out.println(">>> 6 zones initialisées");
        };
    }
}
