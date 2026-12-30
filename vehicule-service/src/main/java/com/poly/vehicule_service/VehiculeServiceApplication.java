package com.poly.vehicule_service;

import com.poly.vehicule_service.entities.Categorie;
import com.poly.vehicule_service.entities.Vehicule;
import com.poly.vehicule_service.repository.CategorieRepository;
import com.poly.vehicule_service.repository.VehiculeRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class VehiculeServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(VehiculeServiceApplication.class, args);
    }

    // Jeu d'essai, insere au demarrage seulement si la base est vide
    @Bean
    CommandLineRunner initDonnees(CategorieRepository categories, VehiculeRepository vehicules) {
        return args -> {
            if (categories.count() > 0) {
                return;
            }
            Categorie citadine = categories.save(Categorie.builder().nom("Citadine").description("Petite voiture de ville").build());
            Categorie suv = categories.save(Categorie.builder().nom("SUV").description("Voiture familiale haute").build());
            Categorie luxe = categories.save(Categorie.builder().nom("Luxe").description("Voiture haut de gamme").build());

            vehicules.save(Vehicule.builder().marque("Kia").modele("Picanto").immatriculation("210 TU 1001").prixParJour(90).disponible(true).categorie(citadine).build());
            vehicules.save(Vehicule.builder().marque("Renault").modele("Clio").immatriculation("215 TU 1002").prixParJour(110).disponible(true).categorie(citadine).build());
            vehicules.save(Vehicule.builder().marque("Hyundai").modele("Tucson").immatriculation("220 TU 1003").prixParJour(220).disponible(true).categorie(suv).build());
            vehicules.save(Vehicule.builder().marque("Dacia").modele("Duster").immatriculation("218 TU 1004").prixParJour(160).disponible(false).categorie(suv).build());
            vehicules.save(Vehicule.builder().marque("Mercedes").modele("Classe C").immatriculation("225 TU 1005").prixParJour(400).disponible(true).categorie(luxe).build());
            System.out.println(">>> [vehicule-service] Jeu d'essai insere");
        };
    }
}
