package org.example.agentservice.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@SuppressWarnings("removal")   // même API Spring AI que dans le TP4
@RestController
@RequiredArgsConstructor
public class AgentController {

    private final ChatClient chatClient;
    private final org.springframework.ai.chat.memory.ChatMemory chatMemory;

    // Poser une question au copilote IA
    // Chaque utilisateur a SA conversation : conversationId = son username (lu dans le JWT)
    @GetMapping("/chat")
    public ResponseEntity<Map<String, String>> chat(@RequestParam String requete,
                                                    Authentication authentication) {
        String conversationId = authentication.getName();

        String reponse = chatClient.prompt()
                .user(requete)
                .advisors(a -> a.param(
                        org.springframework.ai.chat.memory.ChatMemory.CONVERSATION_ID, conversationId))
                .call()
                .content();

        if (reponse == null || reponse.isBlank()) {
            reponse = "Je n'ai pas pu générer de réponse, merci de reformuler la question.";
        }
        return ResponseEntity.ok(Map.of("reponse", reponse));
    }

    // Effacer la mémoire de sa conversation (bouton "Nouvelle conversation" dans Angular)
    @DeleteMapping("/chat/memoire")
    public ResponseEntity<Map<String, String>> effacerMemoire(Authentication authentication) {
        chatMemory.clear(authentication.getName());
        return ResponseEntity.ok(Map.of("message", "Mémoire de la conversation effacée"));
    }
}