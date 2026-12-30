package com.poly.agent_service.dto;

import lombok.Data;

import java.time.LocalDate;

// Une reservation, telle que reservation-service la renvoie
@Data
public class ReservationDTO {
    private Long id;
    private String client;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private Double prixTotal;
    private VehiculeDTO vehicule;
}
