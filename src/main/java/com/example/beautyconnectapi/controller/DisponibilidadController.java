
package com.example.beautyconnectapi.controller;

import com.example.beautyconnectapi.model.dto.disponibilidad.DisponibilidadDTO;
import com.example.beautyconnectapi.model.dto.disponibilidad.DisponibilidadResponseDTO;
import com.example.beautyconnectapi.service.DisponibilidadService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/disponibilidades") // Pluralized and consistent
@RequiredArgsConstructor
public class DisponibilidadController {
    private final DisponibilidadService disponibilidadService;

    @PostMapping
    public ResponseEntity<DisponibilidadResponseDTO> saveDisponibilidad(@Valid @RequestBody DisponibilidadDTO disponibilidadDto) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String uid = authentication.getName();
        return ResponseEntity.ok(disponibilidadService.saveDisponibilidad(disponibilidadDto, uid));
    }

    @GetMapping("/{id}")
    public ResponseEntity<DisponibilidadResponseDTO> getDisponibilidadById(@PathVariable Long id) {
        return ResponseEntity.ok(disponibilidadService.getDisponibilidadById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<DisponibilidadResponseDTO> updateDisponibilidad(@PathVariable Long id, @Valid @RequestBody DisponibilidadDTO disponibilidadDto) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String uid = authentication.getName();
        return ResponseEntity.ok(disponibilidadService.updateDisponibilidad(id, disponibilidadDto, uid));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDisponibilidad(@PathVariable Long id) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String uid = authentication.getName();
        disponibilidadService.deleteDisponibilidad(id, uid);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/por-profesional/{profesionalId}")
    public ResponseEntity<List<DisponibilidadResponseDTO>> getDisponibilidadesPorProfesional(@PathVariable Long profesionalId) {
        return ResponseEntity.ok(disponibilidadService.getDisponibilidadesPorProfesional(profesionalId));
    }
}
