
package com.example.beautyconnectapi.controller;

import com.example.beautyconnectapi.model.dto.ProfesionalServicio.ProfesionalServicioDTO;
import com.example.beautyconnectapi.model.dto.ProfesionalServicio.ProfesionalServicioResponseDTO;
import com.example.beautyconnectapi.service.ProfesionalServicioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/profesional-servicios") // Renamed for consistency
@RequiredArgsConstructor
public class ProfesionalServicioController {

    private final ProfesionalServicioService profesionalServicioService;

    @PostMapping
    public ResponseEntity<ProfesionalServicioResponseDTO> createProfesionalServicio(@Valid @RequestBody ProfesionalServicioDTO profesionalServicioDTO) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String uid = authentication.getName();
        return ResponseEntity.ok(profesionalServicioService.saveProfServicio(profesionalServicioDTO, uid));
    }

    @GetMapping("/by-servicio/{servicioId}")
    public ResponseEntity<List<ProfesionalServicioResponseDTO>> getByServicioId(@PathVariable Long servicioId) {
        return ResponseEntity.ok(profesionalServicioService.getAllByServicioId(servicioId));
    }

    @GetMapping("/by-profesional/{profesionalId}")
    public ResponseEntity<List<ProfesionalServicioResponseDTO>> getByProfesionalId(@PathVariable Long profesionalId){
        return ResponseEntity.ok(profesionalServicioService.getByProfesional(profesionalId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProfesionalServicioResponseDTO> updateProfServicio (@PathVariable Long id, @RequestBody ProfesionalServicioDTO profesionalServicioDTO){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String uid = authentication.getName();
        return ResponseEntity.ok(profesionalServicioService.updateProfServicio(id, profesionalServicioDTO, uid));
    }

    @PatchMapping ("/{id}/estado")
    public ResponseEntity<ProfesionalServicioResponseDTO> cambiarEstado(@PathVariable Long id){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String uid = authentication.getName();
        return ResponseEntity.ok(profesionalServicioService.cambiarEstado(id, uid));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String uid = authentication.getName();
        profesionalServicioService.eliminar(id, uid);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/mis-asignaciones")
    public ResponseEntity<List<ProfesionalServicioResponseDTO>> getMisAsignaciones() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String uid = authentication.getName();
        return ResponseEntity.ok(profesionalServicioService.listarPorUid(uid));
    }
}
