package com.poly.vehicule_service.service;

import com.poly.vehicule_service.dto.CategorieDTO;
import com.poly.vehicule_service.entities.Categorie;
import com.poly.vehicule_service.exception.ConflictException;
import com.poly.vehicule_service.mapper.CategorieMapper;
import com.poly.vehicule_service.repository.CategorieRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class CategorieServiceImpl implements ICategorieService {

    private final CategorieRepository categorieRepository;

    @Override
    public List<CategorieDTO> getAllCategories() {
        return categorieRepository.findAll().stream().map(CategorieMapper::toDTO).toList();
    }

    @Override
    public CategorieDTO saveCategorie(CategorieDTO dto) {
        if (categorieRepository.existsByNom(dto.getNom())) {
            throw new ConflictException("Categorie deja existante : " + dto.getNom());
        }
        Categorie categorie = CategorieMapper.toEntity(dto);
        return CategorieMapper.toDTO(categorieRepository.save(categorie));
    }
}
