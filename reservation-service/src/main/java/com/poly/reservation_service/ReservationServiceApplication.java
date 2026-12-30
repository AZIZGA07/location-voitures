package com.poly.reservation_service;

import com.poly.reservation_service.entities.Reservation;
import com.poly.reservation_service.repository.ReservationRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;

import java.time.LocalDate;

@SpringBootApplication
@EnableFeignClients // Active les interfaces @FeignClient
public class ReservationServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(ReservationServiceApplication.class, args);
    }

    // Jeu d'essai, insere au demarrage seulement si la base est vide
    @Bean
    CommandLineRunner initDonnees(ReservationRepository reservations) {
        return args -> {
            if (reservations.count() > 0) {
                return;
            }
            LocalDate demain = LocalDate.now().plusDays(1);
            reservations.save(Reservation.builder().client("user").vehiculeId(1L)
                    .dateDebut(demain).dateFin(demain.plusDays(3)).prixTotal(270.0).build());
            reservations.save(Reservation.builder().client("user").vehiculeId(3L)
                    .dateDebut(demain).dateFin(demain.plusDays(2)).prixTotal(440.0).build());
            System.out.println(">>> [reservation-service] Jeu d'essai insere");
        };
    }
}
