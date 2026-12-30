package com.poly.reservation_service.model;

import lombok.Data;

// Ce que vehicule-service nous renvoie. Pas de @Entity : aucune table ici
@Data
public class Vehicule {
    private Long id;
    private String marque;
    private String modele;
    private String immatriculation;
    private Double prixParJour;
    private Boolean disponible;
}
