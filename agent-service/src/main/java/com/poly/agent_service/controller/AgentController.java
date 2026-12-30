package com.poly.agent_service.controller;

import com.poly.agent_service.dto.MessageRequest;
import com.poly.agent_service.dto.MessageResponse;
import com.poly.agent_service.tools.LocationAgentTools;
import jakarta.validation.Valid;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/agent")
public class AgentController {

    private final ChatClient chatClient;

    // ChatClient.Builder et ChatMemory sont crees automatiquement par Spring AI
    public AgentController(ChatClient.Builder builder, ChatMemory chatMemory, LocationAgentTools agentTools) {
        this.chatClient = builder
                // Les consignes de l'agent, envoyees a Gemini avec chaque message
                .defaultSystem("Tu es l'assistant d'une agence de location de voitures en Tunisie. "
                        + "Reponds en francais, en quelques phrases simples. "
                        + "Regle stricte : n'invente jamais une voiture, un prix ou une reservation. "
                        + "Appelle toujours un outil pour le catalogue, les reservations et les calculs de prix. "
                        + "Tu peux consulter et calculer, mais pas creer, modifier ou annuler une reservation. "
                        + "Si une information te manque, dis-le clairement.")
                // La memoire : ajoute les anciens messages avant chaque appel
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
                // Les outils que Gemini a le droit d'utiliser
                .defaultTools(agentTools)
                .build();
    }

    @PostMapping("/chat")
    public ResponseEntity<MessageResponse> chat(@Valid @RequestBody MessageRequest request,
                                                Authentication utilisateur) {
        String reponse = chatClient.prompt()
                .user(request.getMessage())
                // Une conversation par utilisateur : son nom vient du jeton JWT
                .advisors(advisor -> advisor.param(ChatMemory.CONVERSATION_ID, utilisateur.getName()))
                .call()      // envoie a Gemini et attend
                .content();  // garde seulement le texte
        return ResponseEntity.ok(new MessageResponse(reponse));
    }
}
