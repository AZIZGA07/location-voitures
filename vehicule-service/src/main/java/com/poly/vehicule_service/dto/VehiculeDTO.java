package com.poly.vehicule_service.dto;

import jakarta.validation.constraints.*;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VehiculeDTO {

    private Long id;

    @NotBlank(message = "La marque est obligatoire")
    private String marque;

    @NotBlank(message = "Le modele est obligatoire")
    private String modele;

    @NotBlank(message = "L'immatriculation est obligatoire")
    private String immatriculation;

    // Double et Boolean (et pas double / boolean) : ils peuvent valoir null,
    // donc @NotNull peut detecter un champ oublie dans le JSON
    @NotNull(message = "Le prix par jour est obligatoire")
    @Positive(message = "Le prix par jour doit etre superieur a 0")
    private Double prixParJour;

    @NotNull(message = "La disponibilite est obligatoire")
    private Boolean disponible;

    // A la place de l'objet Categorie complet : seulement son id et son nom
    @NotNull(message = "La categorie est obligatoire")
    private Long categorieId;

    private String categorieNom;
}
