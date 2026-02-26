package com.example.beautyconnectapi.service;

import com.example.beautyconnectapi.model.dto.profesional.ProfesionalDTO;
import com.example.beautyconnectapi.model.dto.profesional.ProfesionalResponseDTO;

import java.util.List;

public interface ProfesionalService {
    ProfesionalResponseDTO getProfesionalById(Long profesionalId);
    ProfesionalResponseDTO updateProfesional(Long profesionalId, ProfesionalDTO profesionalDto, String uid);
    void deleteProfesional(Long profesionalId, String uid);
    List<ProfesionalResponseDTO> getAllProfesionalesByCentro(Long centroId);
    List<ProfesionalResponseDTO> listarPorUid(String uid);
    ProfesionalResponseDTO crear(ProfesionalDTO dto, String uid);
}
