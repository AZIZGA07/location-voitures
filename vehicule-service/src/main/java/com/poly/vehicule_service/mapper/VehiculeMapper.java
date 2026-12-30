package com.poly.vehicule_service.mapper;

import com.poly.vehicule_service.dto.VehiculeDTO;
import com.poly.vehicule_service.entities.Vehicule;

public class VehiculeMapper {

    // Entite -> DTO : ce qu'on envoie au client
    public static VehiculeDTO toDTO(Vehicule vehicule) {
        VehiculeDTO dto = VehiculeDTO.builder()
                .id(vehicule.getId())
                .marque(vehicule.getMarque())
                .modele(vehicule.getModele())
                .immatriculation(vehicule.getImmatriculation())
                .prixParJour(vehicule.getPrixParJour())
                .disponible(vehicule.isDisponible())
                .build();

        if (vehicule.getCategorie() != null) {
            dto.setCategorieId(vehicule.getCategorie().getId());
            dto.setCategorieNom(vehicule.getCategorie().getNom());
        }
        return dto;
    }

    // DTO -> Entite : ce qu'on enregistre en base
    // L'id est genere par la base et la categorie est chargee par le Service
    public static Vehicule toEntity(VehiculeDTO dto) {
        return Vehicule.builder()
                .marque(dto.getMarque())
                .modele(dto.getModele())
                .immatriculation(dto.getImmatriculation())
                .prixParJour(dto.getPrixParJour())
                .disponible(dto.getDisponible())
                .build();
    }
}
