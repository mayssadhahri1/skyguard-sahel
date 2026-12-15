package org.example.authservice.dto;

import lombok.*;

import java.util.List;

@Data @Builder @AllArgsConstructor @NoArgsConstructor
public class AuthResponse {
    private String token;
    private String username;
    private List<String> roles;   // Angular s'en sert pour afficher les boutons ADMIN
}
