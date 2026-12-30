package com.poly.agent_service.dto;

import lombok.Data;

// Une voiture, telle que vehicule-service la renvoie
@Data
public class VehiculeDTO {
    private Long id;
    private String marque;
    private String modele;
    private String categorieNom;
    private Double prixParJour;
    private Boolean disponible;
}
