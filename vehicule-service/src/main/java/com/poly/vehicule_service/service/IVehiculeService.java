package com.poly.vehicule_service.service;

import com.poly.vehicule_service.dto.VehiculeDTO;

import java.util.List;

public interface IVehiculeService {

    List<VehiculeDTO> getAllVehicules();

    List<VehiculeDTO> getVehiculesDisponibles();

    List<VehiculeDTO> rechercher(String categorie, double prixMax);

    VehiculeDTO getVehicule(Long id);

    VehiculeDTO saveVehicule(VehiculeDTO dto);

    VehiculeDTO updateVehicule(Long id, VehiculeDTO dto);

    void deleteVehicule(Long id);
}
