package com.poly.agent_service.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

// Ce que l'utilisateur ecrit dans le chat
@Data
public class MessageRequest {

    @NotBlank(message = "Le message est obligatoire")
    private String message;
}
