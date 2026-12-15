package org.example.piloteservice;

import org.example.piloteservice.entities.Pilote;
import org.example.piloteservice.entities.TypeLicence;
import org.example.piloteservice.repository.PiloteRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.util.List;

@SpringBootApplication
public class PiloteServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(PiloteServiceApplication.class, args);
    }

    // Jeu d'essai : 4 pilotes insérés au premier démarrage
    @Bean
    CommandLineRunner initPilotes(PiloteRepository repo) {
        return args -> {
            if (repo.count() > 0) return;
            repo.saveAll(List.of(
                    Pilote.builder().nom("Ben Salah").prenom("Ahmed").numeroLicence("TN-DGAC-2021-0147")
                            .typeLicence(TypeLicence.INSPECTION).heuresVol(320).disponible(true).build(),
                    Pilote.builder().nom("Trabelsi").prenom("Yassine").numeroLicence("TN-DGAC-2025-0311")
                            .typeLicence(TypeLicence.INSPECTION).heuresVol(60).disponible(true).build(),
                    Pilote.builder().nom("Gharbi").prenom("Salma").numeroLicence("TN-DGAC-2022-0208")
                            .typeLicence(TypeLicence.AGRICOLE).heuresVol(180).disponible(true).build(),
                    Pilote.builder().nom("Mansouri").prenom("Karim").numeroLicence("TN-DGAC-2023-0254")
                            .typeLicence(TypeLicence.CARTOGRAPHIE).heuresVol(140).disponible(true).build()
            ));
            System.out.println(">>> 4 pilotes initialisés");
        };
    }
}