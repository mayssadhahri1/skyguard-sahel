package org.example.authservice;

import org.example.authservice.entities.AppRole;
import org.example.authservice.entities.AppUser;
import org.example.authservice.repository.RoleRepository;
import org.example.authservice.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.UUID;

@SpringBootApplication
public class AuthServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(AuthServiceApplication.class, args);
    }

    @Bean
    CommandLineRunner commandLineRunner(UserRepository userRepository,
                                        RoleRepository roleRepository,
                                        PasswordEncoder passwordEncoder) {
        return args -> {
            // Créer les rôles s'ils n'existent pas
            if (roleRepository.count() == 0) {
                roleRepository.save(AppRole.builder().nom("USER").build());
                roleRepository.save(AppRole.builder().nom("ADMIN").build());
            }

            AppRole roleUser = roleRepository.findById("USER").get();
            AppRole roleAdmin = roleRepository.findById("ADMIN").get();

            // Créer les utilisateurs si la base est vide
            if (userRepository.count() == 0) {
                // Opérateur de mission (USER)
                userRepository.save(AppUser.builder()
                        .id(UUID.randomUUID().toString())
                        .username("operateur")
                        .password(passwordEncoder.encode("op123"))        // hachage BCrypt
                        .email("operateur@skyguard.tn")
                        .roles(List.of(roleUser))
                        .build());

                // Responsable de flotte (USER + ADMIN)
                userRepository.save(AppUser.builder()
                        .id(UUID.randomUUID().toString())
                        .username("admin")
                        .password(passwordEncoder.encode("admin123"))
                        .email("admin@skyguard.tn")
                        .roles(List.of(roleUser, roleAdmin))
                        .build());

                System.out.println(">>> Utilisateurs initialisés : operateur/op123 (USER), admin/admin123 (ADMIN)");
            }
        };
    }
}