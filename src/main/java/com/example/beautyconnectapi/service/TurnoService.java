package com.example.beautyconnectapi.service;

import com.example.beautyconnectapi.model.dto.turno.TurnoDTO;
import com.example.beautyconnectapi.model.dto.turno.TurnoResponseDTO;
import com.example.beautyconnectapi.model.enums.EstadoTurno;

import java.time.LocalDate;
import java.util.List;

public interface TurnoService {
    TurnoResponseDTO crear(TurnoDTO dto, String uid);
    TurnoResponseDTO obtenerPorId(Long id);
    List<TurnoResponseDTO> listarPorCliente(String uid);
    List<TurnoResponseDTO> obtenerPorCentro(String uid);
    TurnoResponseDTO cambiarEstado(Long turnoId, EstadoTurno nuevoEstado, String uid);
    Long contarTurnosPorDia(LocalDate fecha, String uid);
    Long contarTurnosPorSemana(LocalDate fecha, String uid);
}
