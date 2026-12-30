package com.poly.reservation_service.entities;

import com.poly.reservation_service.model.Vehicule;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "reservations")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String client;

    private LocalDate dateDebut;

    private LocalDate dateFin;

    private Double prixTotal;

    // On enregistre seulement l'id : la voiture est dans la base de vehicule-service
    private Long vehiculeId;

    // @Transient : pas de colonne en base, rempli par Feign a chaque lecture
    @Transient
    private Vehicule vehicule;
}
