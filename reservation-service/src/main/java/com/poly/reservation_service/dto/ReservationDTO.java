package com.poly.reservation_service.dto;

import com.poly.reservation_service.model.Vehicule;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReservationDTO {

    private Long id;

    @NotNull(message = "La date de debut est obligatoire")
    @FutureOrPresent(message = "La date de debut est deja passee")
    private LocalDate dateDebut;

    @NotNull(message = "La date de fin est obligatoire")
    private LocalDate dateFin;

    @NotNull(message = "Le vehicule est obligatoire")
    private Long vehiculeId;

    // Remplis par le serveur, ignores si le client les envoie
    private String client; // vient du jeton JWT
    private Double prixTotal;
    private Vehicule vehicule;
}
