package com.poly.agent_service.tools;

import org.springframework.ai.tool.execution.ToolExecutionExceptionProcessor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// Si un outil echoue, Gemini recoit ce message (en JSON) au lieu de faire planter le chat
@Configuration
public class ErreurOutilConfig {

    @Bean
    public ToolExecutionExceptionProcessor erreurOutil() {
        return exception -> {
            System.err.println(">>> [agent-service] Un outil a echoue : " + exception.getMessage());
            return "{\"erreur\": \"L'outil a echoue : service en panne ou donnees invalides. "
                    + "Dis-le a l'utilisateur, n'invente rien.\"}";
        };
    }
}
