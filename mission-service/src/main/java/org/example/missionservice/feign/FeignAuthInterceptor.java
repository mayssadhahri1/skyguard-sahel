package org.example.missionservice.feign;

import feign.RequestInterceptor;
import feign.RequestTemplate;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

// Recopie le token JWT de l'utilisateur dans chaque appel Feign
// (vers drone-service et pilote-service)
@Component
public class FeignAuthInterceptor implements RequestInterceptor {

    @Override
    public void apply(RequestTemplate template) {
        // 1. Récupérer la requête HTTP en cours (celle reçue par mission-service)
        ServletRequestAttributes attributes =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) return;   // pas de requête en cours

        // 2. Lire son en-tête "Authorization: Bearer <token>"
        HttpServletRequest request = attributes.getRequest();
        String authHeader = request.getHeader("Authorization");

        // 3. Le recopier dans la requête Feign sortante
        if (authHeader != null) {
            template.header("Authorization", authHeader);
        }
    }
}