package com.poly.vehicule_service.service;

import com.poly.vehicule_service.dto.VehiculeDTO;
import com.poly.vehicule_service.entities.Categorie;
import com.poly.vehicule_service.entities.Vehicule;
import com.poly.vehicule_service.exception.ConflictException;
import com.poly.vehicule_service.exception.ResourceNotFoundException;
import com.poly.vehicule_service.mapper.VehiculeMapper;
import com.poly.vehicule_service.repository.CategorieRepository;
import com.poly.vehicule_service.repository.VehiculeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class VehiculeServiceImpl implements IVehiculeService {

    private final VehiculeRepository vehiculeRepository;
    private final CategorieRepository categorieRepository;

    @Override
    public List<VehiculeDTO> getAllVehicules() {
        return vehiculeRepository.findAll().stream().map(VehiculeMapper::toDTO).toList();
    }

    @Override
    public List<VehiculeDTO> getVehiculesDisponibles() {
        return vehiculeRepository.findByDisponibleTrue().stream().map(VehiculeMapper::toDTO).toList();
    }

    @Override
    public List<VehiculeDTO> rechercher(String categorie, double prixMax) {
        return vehiculeRepository.rechercher(categorie, prixMax).stream().map(VehiculeMapper::toDTO).toList();
    }

    @Override
    public VehiculeDTO getVehicule(Long id) {
        return VehiculeMapper.toDTO(chercherVehicule(id));
    }

    @Override
    public VehiculeDTO saveVehicule(VehiculeDTO dto) {
        verifierImmatriculation(dto.getImmatriculation(), null);

        Vehicule vehicule = VehiculeMapper.toEntity(dto);              // 1. DTO -> Entite
        vehicule.setCategorie(chercherCategorie(dto.getCategorieId())); // 2. categorie lue en base
        return VehiculeMapper.toDTO(vehiculeRepository.save(vehicule)); // 3. sauvegarde, Entite -> DTO
    }

    @Override
    public VehiculeDTO updateVehicule(Long id, VehiculeDTO dto) {
        Vehicule vehicule = chercherVehicule(id);
        verifierImmatriculation(dto.getImmatriculation(), id);

        vehicule.setMarque(dto.getMarque());
        vehicule.setModele(dto.getModele());
        vehicule.setImmatriculation(dto.getImmatriculation());
        vehicule.setPrixParJour(dto.getPrixParJour());
        vehicule.setDisponible(dto.getDisponible());
        vehicule.setCategorie(chercherCategorie(dto.getCategorieId()));
        return VehiculeMapper.toDTO(vehiculeRepository.save(vehicule));
    }

    @Override
    public void deleteVehicule(Long id) {
        vehiculeRepository.delete(chercherVehicule(id));
    }

    private Vehicule chercherVehicule(Long id) {
        return vehiculeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicule introuvable avec l'id : " + id));
    }

    private Categorie chercherCategorie(Long id) {
        return categorieRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Categorie introuvable avec l'id : " + id));
    }

    // Refuse une immatriculation deja utilisee par un AUTRE vehicule
    private void verifierImmatriculation(String immatriculation, Long idActuel) {
        vehiculeRepository.findByImmatriculation(immatriculation).ifPresent(existant -> {
            if (!existant.getId().equals(idActuel)) {
                throw new ConflictException("Immatriculation deja utilisee : " + immatriculation);
            }
        });
    }
}
