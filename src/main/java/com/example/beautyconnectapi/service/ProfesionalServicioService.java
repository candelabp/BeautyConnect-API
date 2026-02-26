package com.example.beautyconnectapi.service;

import com.example.beautyconnectapi.model.dto.ProfesionalServicio.ProfesionalServicioDTO;
import com.example.beautyconnectapi.model.dto.ProfesionalServicio.ProfesionalServicioResponseDTO;

import java.util.List;

public interface ProfesionalServicioService {
    ProfesionalServicioResponseDTO saveProfServicio(ProfesionalServicioDTO profesionalServicioDto, String uid);

    ProfesionalServicioResponseDTO updateProfServicio(Long id, ProfesionalServicioDTO profesionalServicioDto, String uid);

    ProfesionalServicioResponseDTO cambiarEstado(Long id, String uid);

    List<ProfesionalServicioResponseDTO> getAllByServicioId(Long servicioId);

    List<ProfesionalServicioResponseDTO> getByProfesional(Long profId);

    void eliminar(Long id, String uid);

    List<ProfesionalServicioResponseDTO> listarPorUid(String uid);
}
