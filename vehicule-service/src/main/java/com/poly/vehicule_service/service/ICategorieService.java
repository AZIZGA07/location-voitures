package com.poly.vehicule_service.service;

import com.poly.vehicule_service.dto.CategorieDTO;

import java.util.List;

public interface ICategorieService {

    List<CategorieDTO> getAllCategories();

    CategorieDTO saveCategorie(CategorieDTO dto);
}
