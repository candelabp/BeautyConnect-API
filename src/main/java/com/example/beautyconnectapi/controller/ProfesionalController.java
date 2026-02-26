
package com.example.beautyconnectapi.controller;

import com.example.beautyconnectapi.model.dto.profesional.ProfesionalDTO;
import com.example.beautyconnectapi.model.dto.profesional.ProfesionalResponseDTO;
import com.example.beautyconnectapi.service.ProfesionalService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/profesionales") // Pluralized for consistency
public class ProfesionalController {
    private final ProfesionalService profesionalService;

    public ProfesionalController(ProfesionalService profesionalService) {
        this.profesionalService = profesionalService;
    }

    @PostMapping
    public ResponseEntity<ProfesionalResponseDTO> crear(@Valid @RequestBody ProfesionalDTO dto) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String uid = authentication.getName();
        return ResponseEntity.ok(profesionalService.crear(dto, uid));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProfesionalResponseDTO> getProfesionalById(@PathVariable("id") Long profesionalId){
        return ResponseEntity.ok(profesionalService.getProfesionalById(profesionalId));
    }

    @PutMapping("/{profesionalId}") // Using PUT for full update semantics
    public ResponseEntity<ProfesionalResponseDTO> updateProfesional(@PathVariable Long profesionalId, @RequestBody ProfesionalDTO profesionalDto) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String uid = authentication.getName();
        return ResponseEntity.ok(profesionalService.updateProfesional(profesionalId, profesionalDto, uid));
    }

    @DeleteMapping("/{profesionalId}")
    public ResponseEntity<Void> deleteProfesional(@PathVariable Long profesionalId) { // Returning 204 No Content is a common practice for delete
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String uid = authentication.getName();
        profesionalService.deleteProfesional(profesionalId, uid);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/centro/{centroId}")
    public ResponseEntity<List<ProfesionalResponseDTO>> getAllProfesionalesByCentro(@PathVariable Long centroId) {
        return ResponseEntity.ok(profesionalService.getAllProfesionalesByCentro(centroId));
    }

    @GetMapping("/mis-profesionales")
    public ResponseEntity<List<ProfesionalResponseDTO>> getMisProfesionales() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String uid = authentication.getName();
        return ResponseEntity.ok(profesionalService.listarPorUid(uid));
    }
}
