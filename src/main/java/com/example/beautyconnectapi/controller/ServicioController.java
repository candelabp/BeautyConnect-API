
package com.example.beautyconnectapi.controller;

import com.example.beautyconnectapi.model.dto.servicio.ServicioDTO;
import com.example.beautyconnectapi.model.dto.servicio.ServicioResponseDTO;
import com.example.beautyconnectapi.service.ServicioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/servicios") // Pluralized
@RequiredArgsConstructor
public class ServicioController {

    private final ServicioService servicioService;

    @PostMapping
    public ResponseEntity<ServicioResponseDTO> crear(@Valid @RequestBody ServicioDTO dto) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String uid = authentication.getName();
        return ResponseEntity.ok(servicioService.crear(dto, uid));
    }

    @GetMapping("/by-centro/{centroId}")
    public ResponseEntity<List<ServicioResponseDTO>> obtenerPorCentro(@PathVariable("centroId") Long centroDeEsteticaId) {
        return ResponseEntity.ok(servicioService.obtenerServiciosPorCentroId(centroDeEsteticaId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ServicioResponseDTO> getById(@PathVariable("id") Long servicioId) {
        return ResponseEntity.ok(servicioService.getServicioById(servicioId));
    }

    @PutMapping("/{id}") // Using PUT for update
    public ResponseEntity<ServicioResponseDTO> update(@PathVariable("id") Long servicioId, @RequestBody ServicioDTO servicioDTO) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String uid = authentication.getName();
        return ResponseEntity.ok(servicioService.updateServicio(servicioId, servicioDTO, uid));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") Long servicioId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String uid = authentication.getName();
        servicioService.deleteServicio(servicioId, uid);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/mis-servicios")
    public ResponseEntity<List<ServicioResponseDTO>> getMisServicios() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String uid = authentication.getName();
        return ResponseEntity.ok(servicioService.listarPorUid(uid));
    }
}
