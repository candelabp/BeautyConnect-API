package com.example.beautyconnectapi.service;

import com.example.beautyconnectapi.model.dto.disponibilidad.DisponibilidadDTO;
import com.example.beautyconnectapi.model.dto.disponibilidad.DisponibilidadResponseDTO;

import java.util.List;

public interface DisponibilidadService {
    DisponibilidadResponseDTO saveDisponibilidad(DisponibilidadDTO disponibilidadDto, String uid);
    DisponibilidadResponseDTO getDisponibilidadById(Long disponibilidadId);
    DisponibilidadResponseDTO updateDisponibilidad(Long disponibilidadId, DisponibilidadDTO disponibilidadDto, String uid);
    void deleteDisponibilidad(Long disponibilidadId, String uid);
    List<DisponibilidadResponseDTO> getDisponibilidadesPorProfesional(Long profesionalId);
}
