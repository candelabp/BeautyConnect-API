
package com.example.beautyconnectapi.service.impl;

import com.example.beautyconnectapi.config.mapper.DisponibilidadMapper;
import com.example.beautyconnectapi.exception.BusinessConflictException;
import com.example.beautyconnectapi.exception.ResourceNotFoundException;
import com.example.beautyconnectapi.model.dto.disponibilidad.DisponibilidadDTO;
import com.example.beautyconnectapi.model.dto.disponibilidad.DisponibilidadResponseDTO;
import com.example.beautyconnectapi.model.entity.Disponibilidad;
import com.example.beautyconnectapi.model.entity.ProfesionalServicio;
import com.example.beautyconnectapi.repository.DisponibilidadRepository;
import com.example.beautyconnectapi.repository.ProfesionalServicioRepository;
import com.example.beautyconnectapi.service.DisponibilidadService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class DisponibilidadServiceImpl implements DisponibilidadService {
    private final DisponibilidadRepository disponibilidadRepository;
    private final DisponibilidadMapper disponibilidadMapper;
    private final ProfesionalServicioRepository profesionalServicioRepository;

    public DisponibilidadServiceImpl(DisponibilidadRepository disponibilidadRepository, DisponibilidadMapper disponibilidadMapper, ProfesionalServicioRepository profesionalServicioRepository) {
        this.disponibilidadRepository = disponibilidadRepository;
        this.disponibilidadMapper = disponibilidadMapper;
        this.profesionalServicioRepository = profesionalServicioRepository;
    }

    @Override
    @Transactional
    public DisponibilidadResponseDTO saveDisponibilidad(DisponibilidadDTO disponibilidadDto, String uid) {
        ProfesionalServicio profesionalServicio = profesionalServicioRepository.findById(disponibilidadDto.getProfesionalServicioId())
                .orElseThrow(() -> new ResourceNotFoundException("ProfesionalServicio", disponibilidadDto.getProfesionalServicioId()));

        validateOwnership(profesionalServicio, uid);

        Disponibilidad disponibilidad = disponibilidadMapper.toEntity(disponibilidadDto);
        disponibilidad.setProfesionalServicio(profesionalServicio);
        disponibilidad.setActive(true);

        Disponibilidad saved = disponibilidadRepository.save(disponibilidad);
        return disponibilidadMapper.toResponseDTO(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public DisponibilidadResponseDTO getDisponibilidadById(Long disponibilidadId) {
        Disponibilidad disponibilidad = disponibilidadRepository.findById(disponibilidadId)
                .orElseThrow(() -> new ResourceNotFoundException("Disponibilidad", disponibilidadId));
        return disponibilidadMapper.toResponseDTO(disponibilidad);
    }

    @Override
    @Transactional
    public DisponibilidadResponseDTO updateDisponibilidad(Long disponibilidadId, DisponibilidadDTO disponibilidadDto, String uid) {
        Disponibilidad disponibilidad = disponibilidadRepository.findById(disponibilidadId)
                .orElseThrow(() -> new ResourceNotFoundException("Disponibilidad", disponibilidadId));

        validateOwnership(disponibilidad.getProfesionalServicio(), uid);

        if (disponibilidadDto.getFecha() != null) {
            disponibilidad.setFecha(disponibilidadDto.getFecha());
        }
        if (disponibilidadDto.getHoraInicio() != null) {
            disponibilidad.setHoraInicio(disponibilidadDto.getHoraInicio());
        }
        if (disponibilidadDto.getHoraFinalizacion() != null) {
            disponibilidad.setHoraFinalizacion(disponibilidadDto.getHoraFinalizacion());
        }

        Disponibilidad updated = disponibilidadRepository.save(disponibilidad);
        return disponibilidadMapper.toResponseDTO(updated);
    }

    @Override
    @Transactional
    public void deleteDisponibilidad(Long disponibilidadId, String uid) {
        Disponibilidad disponibilidad = disponibilidadRepository.findById(disponibilidadId)
                .orElseThrow(() -> new ResourceNotFoundException("Disponibilidad", disponibilidadId));

        validateOwnership(disponibilidad.getProfesionalServicio(), uid);

        disponibilidad.setActive(false); // Soft delete
        disponibilidadRepository.save(disponibilidad);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DisponibilidadResponseDTO> getDisponibilidadesPorProfesional(Long profesionalId) {
        List<Disponibilidad> disponibilidades = disponibilidadRepository.findByProfesionalServicio_Profesional_Id(profesionalId);
        return disponibilidades.stream()
                .map(disponibilidadMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    private void validateOwnership(ProfesionalServicio profesionalServicio, String uid) {
        String ownerUid = profesionalServicio.getProfesional().getCentroDeEstetica().getPrestadorDeServicio().getUsuario().getUid();
        if (!ownerUid.equals(uid)) {
            throw new BusinessConflictException("No tiene permisos para gestionar la disponibilidad de este profesional.");
        }
    }
}
