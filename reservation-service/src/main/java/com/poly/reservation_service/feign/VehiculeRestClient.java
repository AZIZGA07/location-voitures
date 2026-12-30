package com.poly.reservation_service.feign;

import com.poly.reservation_service.model.Vehicule;
import feign.FeignException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

// Le nom est celui inscrit dans Eureka : aucune adresse ecrite en dur
@FeignClient(name = "vehicule-service")
public interface VehiculeRestClient {

    // Appelle GET /vehicules/{id} dans vehicule-service
    @GetMapping("/vehicules/{id}")
    @CircuitBreaker(name = "vehiculeService", fallbackMethod = "getDefaultVehicule")
    Vehicule getVehiculeById(@PathVariable("id") Long id);

    // Plan B : appele automatiquement si vehicule-service est en panne
    default Vehicule getDefaultVehicule(Long id, Exception exception) {
        Vehicule vehicule = new Vehicule();
        vehicule.setId(id);
        vehicule.setMarque("Vehicule temporairement indisponible");
        vehicule.setDisponible(false);
        return vehicule;
    }

    // Cas 404 : vehicule-service marche, mais cette voiture n'existe pas
    default Vehicule getDefaultVehicule(Long id, FeignException.NotFound exception) {
        return null;
    }
}
