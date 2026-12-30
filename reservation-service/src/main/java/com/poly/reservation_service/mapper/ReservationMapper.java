package com.poly.reservation_service.mapper;

import com.poly.reservation_service.dto.ReservationDTO;
import com.poly.reservation_service.entities.Reservation;

public class ReservationMapper {

    public static ReservationDTO toDTO(Reservation reservation) {
        return ReservationDTO.builder()
                .id(reservation.getId())
                .client(reservation.getClient())
                .dateDebut(reservation.getDateDebut())
                .dateFin(reservation.getDateFin())
                .prixTotal(reservation.getPrixTotal())
                .vehiculeId(reservation.getVehiculeId())
                .vehicule(reservation.getVehicule())
                .build();
    }
}
