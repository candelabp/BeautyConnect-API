
package com.example.beautyconnectapi.controller;

import com.example.beautyconnectapi.model.dto.centroDeEstetica.CentroDeEsteticaDTO;
import com.example.beautyconnectapi.model.dto.centroDeEstetica.CentroDeEsteticaResponseDTO;
import com.example.beautyconnectapi.model.enums.Estado;
import com.example.beautyconnectapi.service.CentroDeEsteticaService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/centrodeestetica")
public class CentroDeEsteticaController {

    private final CentroDeEsteticaService centroDeEsteticaService;

    public CentroDeEsteticaController(CentroDeEsteticaService centroDeEsteticaService) {
        this.centroDeEsteticaService = centroDeEsteticaService;
    }

    @PostMapping
    public ResponseEntity<CentroDeEsteticaResponseDTO> registrar(@Valid @RequestBody CentroDeEsteticaDTO dto) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String uid = authentication.getName(); // UID from Firebase
        return ResponseEntity.ok(centroDeEsteticaService.registrar(dto, uid));
    }

    @GetMapping
    public ResponseEntity<List<CentroDeEsteticaResponseDTO>> listar() {
        return ResponseEntity.ok(centroDeEsteticaService.listar());
    }

    @GetMapping("/{id}")
    public ResponseEntity<CentroDeEsteticaResponseDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(centroDeEsteticaService.obtenerPorId(id));
    }

    @PatchMapping("/update/{id}")
    public ResponseEntity<CentroDeEsteticaResponseDTO> actualizar(@PathVariable Long id, @RequestBody CentroDeEsteticaDTO dto) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String uid = authentication.getName();
        return ResponseEntity.ok(centroDeEsteticaService.actualizar(id, dto, uid));
    }

    @GetMapping("/listarEstado/estado/{estado}")
    public ResponseEntity<List<CentroDeEsteticaResponseDTO>> listarPorEstado(@PathVariable Estado estado) {
        return ResponseEntity.ok(centroDeEsteticaService.listarPorEstado(estado));
    }

    @GetMapping("/listarEstado/estado/{estado}/activo/{active}")
    public ResponseEntity<List<CentroDeEsteticaResponseDTO>> listarPorEstadoyActive(@PathVariable Estado estado, @PathVariable boolean active) {
        return ResponseEntity.ok(centroDeEsteticaService.listarPorEstadoyActive(estado, active));
    }

    @PutMapping("/cambiarEstado/centro/{id}/estado/{estado}")
    public ResponseEntity<CentroDeEsteticaResponseDTO> cambiarEstado(@PathVariable Long id, @PathVariable Estado estado) {
        return ResponseEntity.ok(centroDeEsteticaService.cambiarEstado(id, estado));
    }

    @GetMapping("/mi-centro-id")
    public ResponseEntity<Map<String, Long>> getMiCentroId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String uid = authentication.getName();
        Long id = centroDeEsteticaService.obtenerIdPorUid(uid);
        return ResponseEntity.ok(Map.of("id", id));
    }

    @GetMapping("/centro-prestador/{id}")
    public CentroDeEsteticaResponseDTO obtenerPorPrestador(@PathVariable Long id){
        return centroDeEsteticaService.obtenerPorPrestador(id);
    }

    @PatchMapping("/activar_desactivar/{id}")
    public ResponseEntity<CentroDeEsteticaResponseDTO> activar_descativar(@PathVariable Long id) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String uid = authentication.getName();
        return ResponseEntity.ok(centroDeEsteticaService.activar_desactivar(id, uid));
    }
}
