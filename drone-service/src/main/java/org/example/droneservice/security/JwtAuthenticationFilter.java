package org.example.droneservice.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@AllArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                    @NonNull HttpServletResponse response,
                                    @NonNull FilterChain filterChain)
            throws ServletException, IOException {

        // 1. Lire l'en-tête "Authorization: Bearer <token>"
        final String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);   // pas de token : les règles décideront (403)
            return;
        }

        // 2. Enlever "Bearer " (7 caractères) pour garder le token seul
        final String jwt = authHeader.substring(7);
        try {
            // 3. Vérifier la signature et lire le contenu
            final Claims claims = jwtService.extractAllClaims(jwt);
            List<String> roles = claims.get("roles", List.class);

            // 4. Déclarer l'utilisateur comme connecté, avec ses rôles (sans base de données)
            UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                    claims.getSubject(), null, AuthorityUtils.createAuthorityList(roles));
            authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
            SecurityContextHolder.getContext().setAuthentication(authToken);

        } catch (JwtException | IllegalArgumentException e) {
            // Token modifié, expiré ou mal formé : 401
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Jeton JWT invalide ou expiré");
            return;
        }

        // 5. Continuer vers le controller
        filterChain.doFilter(request, response);
    }
}