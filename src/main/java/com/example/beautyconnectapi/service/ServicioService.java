package com.example.beautyconnectapi.service;

import com.example.beautyconnectapi.model.dto.servicio.ServicioDTO;
import com.example.beautyconnectapi.model.dto.servicio.ServicioResponseDTO;

import java.util.List;

public interface ServicioService {
    ServicioResponseDTO getServicioById(Long servicioId);
    ServicioResponseDTO updateServicio(Long servicioId, ServicioDTO servicioDTO, String uid);
    void deleteServicio(Long servicioId, String uid);
    List<ServicioResponseDTO> obtenerServiciosPorCentroId(Long centroDeEsteticaId);
    List<ServicioResponseDTO> getAllServicios();
    List<ServicioResponseDTO> listarPorUid(String uid);
    ServicioResponseDTO crear(ServicioDTO dto, String uid);
}
