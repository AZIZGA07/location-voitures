package com.poly.vehicule_service.repository;

import com.poly.vehicule_service.entities.Vehicule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VehiculeRepository extends JpaRepository<Vehicule, Long> {

    // Requetes derivees : Spring construit le SQL a partir du nom de la methode
    List<Vehicule> findByDisponibleTrue();

    Optional<Vehicule> findByImmatriculation(String immatriculation);

    // Requete JPQL : on ecrit avec les noms des classes Java, pas des tables
    @Query("SELECT v FROM Vehicule v WHERE v.categorie.nom = :nomCategorie AND v.prixParJour <= :prixMax")
    List<Vehicule> rechercher(@Param("nomCategorie") String nomCategorie, @Param("prixMax") double prixMax);
}
