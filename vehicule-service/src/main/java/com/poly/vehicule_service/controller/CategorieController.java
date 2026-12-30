package com.poly.vehicule_service.controller;

import com.poly.vehicule_service.dto.CategorieDTO;
import com.poly.vehicule_service.service.ICategorieService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/categories")
@RequiredArgsConstructor
public class CategorieController {

    private final ICategorieService categorieService;

    @GetMapping
    public ResponseEntity<List<CategorieDTO>> getAll() {
        return ResponseEntity.ok(categorieService.getAllCategories());
    }

    @PostMapping
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<CategorieDTO> add(@Valid @RequestBody CategorieDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(categorieService.saveCategorie(dto));
    }
}
