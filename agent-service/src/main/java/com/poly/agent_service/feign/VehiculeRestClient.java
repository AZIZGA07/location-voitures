package com.poly.agent_service.feign;

import com.poly.agent_service.dto.VehiculeDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@FeignClient(name = "vehicule-service")
public interface VehiculeRestClient {

    @GetMapping("/vehicules")
    List<VehiculeDTO> getAllVehicules();
}
