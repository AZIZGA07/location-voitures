package com.poly.reservation_service.repository;

import com.poly.reservation_service.entities.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    // Les reservations d'un seul client
    List<Reservation> findByClient(String client);

    // Reservations de ce vehicule qui se chevauchent avec la periode demandee
    @Query("SELECT r FROM Reservation r WHERE r.vehiculeId = :vehiculeId "
            + "AND r.dateDebut < :fin AND r.dateFin > :debut")
    List<Reservation> trouverChevauchements(@Param("vehiculeId") Long vehiculeId,
                                            @Param("debut") LocalDate debut,
                                            @Param("fin") LocalDate fin);
}
