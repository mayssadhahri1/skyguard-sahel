package org.example.agentservice.config;

import org.example.agentservice.tools.DroneOpsTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@SuppressWarnings("removal")   // même chose que dans le TP : API Spring AI encore valide
@Configuration
public class ChatClientConfig {

    // Prompt système métier : rôle de l'agent + règles anti-hallucination
    private static final String PROMPT_SYSTEME = """
            Tu es le copilote de mission de SkyGuard Sahel, une entreprise tunisienne
            d'inspection par drone (lignes électriques, parcs solaires, oliveraies du Sahel).
            Tu réponds en français, de façon courte et professionnelle.
            Tu utilises TOUJOURS les outils pour obtenir les drones, pilotes et anomalies.
            Tu n'inventes jamais de drone, de pilote, de chiffre ou de résultat de calcul.
            Pour l'autonomie et le risque, tu appelles obligatoirement les outils de calcul.
            Si une information manque (id du drone, distance, vent...), tu la demandes clairement.
            Tu refuses poliment les questions sans rapport avec les drones et les missions.
            """;

    @Bean
    public ChatClient chatClient(ChatClient.Builder builder,
                                 ChatMemory chatMemory,
                                 DroneOpsTools droneOpsTools) {
        return builder
                .defaultSystem(PROMPT_SYSTEME)
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
                .defaultTools(droneOpsTools)
                .build();
    }
}