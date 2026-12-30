package com.poly.vehicule_service.controller;

import com.poly.vehicule_service.dto.VehiculeDTO;
import com.poly.vehicule_service.service.IVehiculeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/vehicules")
@RequiredArgsConstructor
public class VehiculeController {

    private final IVehiculeService vehiculeService;

    @GetMapping
    public ResponseEntity<List<VehiculeDTO>> getAll() {
        return ResponseEntity.ok(vehiculeService.getAllVehicules());
    }

    @GetMapping("/disponibles")
    public ResponseEntity<List<VehiculeDTO>> getDisponibles() {
        return ResponseEntity.ok(vehiculeService.getVehiculesDisponibles());
    }

    // Exemple : /vehicules/search?categorie=SUV&prixMax=200
    @GetMapping("/search")
    public ResponseEntity<List<VehiculeDTO>> search(@RequestParam String categorie, @RequestParam double prixMax) {
        return ResponseEntity.ok(vehiculeService.rechercher(categorie, prixMax));
    }

    @GetMapping("/{id}")
    public ResponseEntity<VehiculeDTO> getOne(@PathVariable Long id) {
        return ResponseEntity.ok(vehiculeService.getVehicule(id));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<VehiculeDTO> add(@Valid @RequestBody VehiculeDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(vehiculeService.saveVehicule(dto));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<VehiculeDTO> update(@PathVariable Long id, @Valid @RequestBody VehiculeDTO dto) {
        return ResponseEntity.ok(vehiculeService.updateVehicule(id, dto));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        vehiculeService.deleteVehicule(id);
        return ResponseEntity.noContent().build();
    }
}
