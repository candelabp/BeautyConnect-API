
package com.example.beautyconnectapi.controller;

import com.example.beautyconnectapi.model.dto.turno.TurnoDTO;
import com.example.beautyconnectapi.model.dto.turno.TurnoResponseDTO;
import com.example.beautyconnectapi.model.enums.EstadoTurno;
import com.example.beautyconnectapi.service.TurnoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/turnos")
@RequiredArgsConstructor
public class TurnoController {

    private final TurnoService turnoService;

    @PostMapping
    public ResponseEntity<TurnoResponseDTO> crear(@Valid @RequestBody TurnoDTO dto) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String uid = authentication.getName();
        return ResponseEntity.ok(turnoService.crear(dto, uid));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TurnoResponseDTO> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(turnoService.obtenerPorId(id));
    }

    @GetMapping("/mis-turnos")
    public ResponseEntity<List<TurnoResponseDTO>> getMisTurnos() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String uid = authentication.getName();
        return ResponseEntity.ok(turnoService.listarPorCliente(uid));
    }

    @GetMapping("/centro/turnos")
    public ResponseEntity<List<TurnoResponseDTO>> getTurnosDelCentro() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String uid = authentication.getName();
        return ResponseEntity.ok(turnoService.obtenerPorCentro(uid));
    }

    @PatchMapping("/{id}/estado/{estado}")
    public ResponseEntity<TurnoResponseDTO> cambiarEstado(@PathVariable Long id, @PathVariable EstadoTurno estado) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String uid = authentication.getName();
        return ResponseEntity.ok(turnoService.cambiarEstado(id, estado, uid));
    }

    @GetMapping("/centro/contar-por-fecha/{fecha}")
    public ResponseEntity<Long> contarPorFecha(@PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String uid = authentication.getName();
        Long cantidad = turnoService.contarTurnosPorDia(fecha, uid);
        return ResponseEntity.ok(cantidad);
    }

    @GetMapping("/centro/contar-por-semana/{fecha}")
    public ResponseEntity<Long> contarPorSemana(@PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String uid = authentication.getName();
        Long cantidad = turnoService.contarTurnosPorSemana(fecha, uid);
        return ResponseEntity.ok(cantidad);
    }
}
