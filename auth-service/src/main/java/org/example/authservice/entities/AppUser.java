package org.example.authservice.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AppUser {
    @Id
    private String id;                    // UUID, comme dans le TP2

    @Column(unique = true)
    private String username;

    private String password;              // haché avec BCrypt, jamais en clair
    private String email;

    @ManyToMany(fetch = FetchType.EAGER)  // EAGER : rôles chargés avec l'utilisateur (voir TP2)
    private List<AppRole> roles;
}