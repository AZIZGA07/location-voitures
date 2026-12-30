package com.poly.reservation_service.service;

import com.poly.reservation_service.dto.ReservationDTO;
import com.poly.reservation_service.entities.Reservation;
import com.poly.reservation_service.exception.BadRequestException;
import com.poly.reservation_service.exception.ConflictException;
import com.poly.reservation_service.exception.ResourceNotFoundException;
import com.poly.reservation_service.exception.ServiceIndisponibleException;
import com.poly.reservation_service.feign.VehiculeRestClient;
import com.poly.reservation_service.mapper.ReservationMapper;
import com.poly.reservation_service.model.Vehicule;
import com.poly.reservation_service.repository.ReservationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class ReservationServiceImpl implements IReservationService {

    private final ReservationRepository reservationRepository;
    private final VehiculeRestClient vehiculeRestClient;

    @Override
    public List<ReservationDTO> getAllReservations() {
        // ADMIN voit tout, USER voit seulement les siennes
        List<Reservation> reservations = estAdmin()
                ? reservationRepository.findAll()
                : reservationRepository.findByClient(nomConnecte());
        return reservations.stream().map(this::ajouterVehicule).toList();
    }

    @Override
    public ReservationDTO getReservation(Long id) {
        return ajouterVehicule(chercherReservation(id));
    }

    @Override
    public ReservationDTO saveReservation(ReservationDTO dto) {
        Reservation reservation = new Reservation();
        reservation.setClient(nomConnecte()); // le nom vient du jeton, pas du formulaire
        return reserver(reservation, dto);
    }

    @Override
    public ReservationDTO updateReservation(Long id, ReservationDTO dto) {
        return reserver(chercherReservation(id), dto);
    }

    @Override
    public void deleteReservation(Long id) {
        reservationRepository.delete(chercherReservation(id));
    }

    // Meme regles pour creer et modifier une reservation
    private ReservationDTO reserver(Reservation reservation, ReservationDTO dto) {
        // 1. Les dates sont-elles logiques ?
        if (!dto.getDateFin().isAfter(dto.getDateDebut())) {
            throw new BadRequestException("La date de fin doit etre apres la date de debut");
        }

        // 2. Demander la voiture a vehicule-service (Feign)
        Vehicule vehicule = vehiculeRestClient.getVehiculeById(dto.getVehiculeId());
        if (vehicule == null) {
            throw new ResourceNotFoundException("Vehicule introuvable avec l'id : " + dto.getVehiculeId());
        }
        if (vehicule.getPrixParJour() == null) { // plan B : pas de prix, donc impossible de reserver
            throw new ServiceIndisponibleException("Service vehicules en panne, reessayez plus tard");
        }
        if (!vehicule.getDisponible()) {
            throw new ConflictException("Ce vehicule n'est pas disponible a la location");
        }

        // 3. Deja reservee a ces dates par une AUTRE reservation ?
        boolean dejaReserve = reservationRepository
                .trouverChevauchements(dto.getVehiculeId(), dto.getDateDebut(), dto.getDateFin())
                .stream()
                .anyMatch(autre -> !autre.getId().equals(reservation.getId()));
        if (dejaReserve) {
            throw new ConflictException("Ce vehicule est deja reserve pour ces dates");
        }

        // 4. Calculer le prix et enregistrer
        long jours = ChronoUnit.DAYS.between(dto.getDateDebut(), dto.getDateFin());
        reservation.setDateDebut(dto.getDateDebut());
        reservation.setDateFin(dto.getDateFin());
        reservation.setVehiculeId(vehicule.getId());
        reservation.setPrixTotal(jours * vehicule.getPrixParJour());
        reservation.setVehicule(vehicule);
        return ReservationMapper.toDTO(reservationRepository.save(reservation));
    }

    // Complete la reservation avec les details de la voiture
    private ReservationDTO ajouterVehicule(Reservation reservation) {
        reservation.setVehicule(vehiculeRestClient.getVehiculeById(reservation.getVehiculeId()));
        return ReservationMapper.toDTO(reservation);
    }

    // Utilisee par consulter, modifier et supprimer : le controle est donc fait une seule fois, ici
    private Reservation chercherReservation(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation introuvable avec l'id : " + id));
        if (!estAdmin() && !nomConnecte().equals(reservation.getClient())) {
            throw new AccessDeniedException("Cette reservation appartient a un autre client");
        }
        return reservation;
    }

    // L'utilisateur que JwtAuthenticationFilter a enregistre pour cette requete
    private Authentication connecte() {
        return SecurityContextHolder.getContext().getAuthentication();
    }

    private String nomConnecte() {
        return connecte().getName();
    }

    private boolean estAdmin() {
        return connecte().getAuthorities().stream()
                .anyMatch(role -> "ADMIN".equals(role.getAuthority()));
    }
}
