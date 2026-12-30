package com.poly.vehicule_service.entities;

import jakarta.persistence.*;
import lombok.*;

import java.util.List;

@Entity
@Table(name = "categories")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Categorie {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String nom;

    private String description;

    // mappedBy : la cle etrangere est geree par le champ "categorie" de Vehicule
    @OneToMany(mappedBy = "categorie", fetch = FetchType.LAZY)
    private List<Vehicule> vehicules;
}
