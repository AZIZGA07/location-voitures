package com.poly.agent_service.tools;

import com.poly.agent_service.dto.ReservationDTO;
import com.poly.agent_service.dto.VehiculeDTO;
import com.poly.agent_service.feign.ReservationRestClient;
import com.poly.agent_service.feign.VehiculeRestClient;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.List;

// Les actions que Gemini peut demander. Il lit les descriptions, pas le code Java
@Component
@RequiredArgsConstructor
public class LocationAgentTools {

    private final VehiculeRestClient vehiculeRestClient;
    private final ReservationRestClient reservationRestClient;

    // Outil 1 : appelle vehicule-service avec Feign
    @Tool(description = "Consulte toutes les voitures de l'agence : marque, modele, categorie, "
            + "prix par jour en DT et disponibilite")
    public List<VehiculeDTO> consulterCatalogue() {
        return vehiculeRestClient.getAllVehicules();
    }

    // Outil 2 : appelle reservation-service avec Feign et le jeton de l'utilisateur
    @Tool(description = "Consulte les reservations de l'utilisateur connecte : voiture, dates et prix total. "
            + "Un administrateur recoit les reservations de tous les clients")
    public List<ReservationDTO> consulterReservations() {
        return reservationRestClient.getReservations();
    }

    // Outil 3 : calcul en Java, donc toujours exact
    @Tool(description = "Calcule le prix total en DT d'une location. A utiliser pour tout calcul de prix")
    public double calculerDevis(
            @ToolParam(description = "Prix par jour de la voiture en DT, lu dans le catalogue") double prixParJour,
            @ToolParam(description = "Nombre de jours de location, au moins 1") int nombreJours) {
        if (nombreJours < 1) {
            throw new IllegalArgumentException("Le nombre de jours doit etre au moins 1");
        }
        return prixParJour * nombreJours;
    }
}
