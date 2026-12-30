package com.poly.vehicule_service.entities;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "vehicules")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Vehicule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String marque;

    private String modele;

    @Column(unique = true, nullable = false)
    private String immatriculation;

    private double prixParJour;

    // false = vehicule retire de la location (panne, entretien...)
    private boolean disponible;

    // Plusieurs vehicules appartiennent a une categorie
    @ManyToOne
    @JoinColumn(name = "categorie_id")
    private Categorie categorie;
}
