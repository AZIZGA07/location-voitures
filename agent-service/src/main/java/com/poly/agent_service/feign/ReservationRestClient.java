package com.poly.agent_service.feign;

import com.poly.agent_service.dto.ReservationDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@FeignClient(name = "reservation-service")
public interface ReservationRestClient {

    // reservation-service renvoie seulement les reservations du proprietaire du jeton
    @GetMapping("/reservations")
    List<ReservationDTO> getReservations();
}
