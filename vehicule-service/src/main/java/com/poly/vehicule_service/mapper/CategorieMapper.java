package com.poly.vehicule_service.mapper;

import com.poly.vehicule_service.dto.CategorieDTO;
import com.poly.vehicule_service.entities.Categorie;

public class CategorieMapper {

    public static CategorieDTO toDTO(Categorie categorie) {
        return CategorieDTO.builder()
                .id(categorie.getId())
                .nom(categorie.getNom())
                .description(categorie.getDescription())
                .build();
    }

    public static Categorie toEntity(CategorieDTO dto) {
        return Categorie.builder()
                .nom(dto.getNom())
                .description(dto.getDescription())
                .build();
    }
}
