package com.poly.reservation_service.service;

import com.poly.reservation_service.dto.ReservationDTO;

import java.util.List;

public interface IReservationService {

    List<ReservationDTO> getAllReservations();

    ReservationDTO getReservation(Long id);

    ReservationDTO saveReservation(ReservationDTO dto);

    ReservationDTO updateReservation(Long id, ReservationDTO dto);

    void deleteReservation(Long id);
}
