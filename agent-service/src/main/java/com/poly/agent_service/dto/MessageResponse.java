package com.poly.agent_service.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

// Ce que l'agent repond
@Data
@AllArgsConstructor
public class MessageResponse {
    private String reponse;
}
