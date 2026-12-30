package com.poly.vehicule_service.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CategorieDTO {

    private Long id;

    @NotBlank(message = "Le nom de la categorie est obligatoire")
    private String nom;

    private String description;
}
