package com.poly.vehicule_service.repository;

import com.poly.vehicule_service.entities.Categorie;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CategorieRepository extends JpaRepository<Categorie, Long> {

    boolean existsByNom(String nom);
}
