package org.example.authservice.security;

import lombok.AllArgsConstructor;
import org.example.authservice.entities.AppUser;
import org.example.authservice.repository.UserRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@AllArgsConstructor
public class BeanConfig {

    private final UserRepository userRepository;

    // 1. Guichet unique : coordinateur central injecté dans l'AuthController
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    // 2. Exécutant technique : associe UserDetailsService et PasswordEncoder pour valider le login
    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider(userDetailsService());
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    // 3. Recherche de l'utilisateur : charge l'AppUser depuis la BD et le traduit en UserDetails Spring
    @Bean
    public UserDetailsService userDetailsService() {
        return username -> {
            AppUser appUser = userRepository.findByUsername(username);
            if (appUser == null) {
                throw new UsernameNotFoundException("Utilisateur non trouvé");
            }
            return new User(
                    appUser.getUsername(),
                    appUser.getPassword(),
                    appUser.getRoles().stream()
                            .map(role -> new SimpleGrantedAuthority(role.getNom()))
                            .toList()
            );
        };
    }

    // 4. Chiffrement : BCrypt pour hacher et vérifier les mots de passe
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}