
package com.example.beautyconnectapi.service.impl;

import com.example.beautyconnectapi.config.mapper.ProfesionalServicioMapper;
import com.example.beautyconnectapi.exception.BusinessConflictException;
import com.example.beautyconnectapi.exception.ResourceNotFoundException;
import com.example.beautyconnectapi.model.dto.ProfesionalServicio.ProfesionalServicioDTO;
import com.example.beautyconnectapi.model.dto.ProfesionalServicio.ProfesionalServicioResponseDTO;
import com.example.beautyconnectapi.model.entity.*;
import com.example.beautyconnectapi.repository.CentroDeEsteticaRepository;
import com.example.beautyconnectapi.repository.ProfesionalRepository;
import com.example.beautyconnectapi.repository.ProfesionalServicioRepository;
import com.example.beautyconnectapi.repository.ServicioRepository;
import com.example.beautyconnectapi.service.ProfesionalServicioService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProfesionalServicioServiceImpl implements ProfesionalServicioService {
    private final ProfesionalServicioRepository profesionalServicioRepository;
    private final ProfesionalServicioMapper profesionalServicioMapper;
    private final ProfesionalRepository profesionalRepository;
    private final ServicioRepository servicioRepository;
    private final CentroDeEsteticaRepository centroDeEsteticaRepository;

    public ProfesionalServicioServiceImpl(ProfesionalServicioRepository profesionalServicioRepository, ProfesionalServicioMapper profesionalServicioMapper, ProfesionalRepository profesionalRepository, ServicioRepository servicioRepository, CentroDeEsteticaRepository centroDeEsteticaRepository) {
        this.profesionalServicioRepository = profesionalServicioRepository;
        this.profesionalServicioMapper = profesionalServicioMapper;
        this.profesionalRepository = profesionalRepository;
        this.servicioRepository = servicioRepository;
        this.centroDeEsteticaRepository = centroDeEsteticaRepository;
    }

    @Override
    @Transactional
    public ProfesionalServicioResponseDTO saveProfServicio(ProfesionalServicioDTO dto, String uid) {
        CentroDeEstetica centro = centroDeEsteticaRepository.findByPrestadorDeServicioUsuarioUid(uid)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró un centro de estética para el usuario actual."));

        Profesional profesional = profesionalRepository.findById(dto.getProfesionalId())
                .orElseThrow(() -> new ResourceNotFoundException("Profesional", dto.getProfesionalId()));

        Servicio servicio = servicioRepository.findById(dto.getServicioId())
                .orElseThrow(() -> new ResourceNotFoundException("Servicio", dto.getServicioId()));

        if (!profesional.getCentroDeEstetica().getId().equals(centro.getId()) || !servicio.getCentroDeEstetica().getId().equals(centro.getId())) {
            throw new BusinessConflictException("El profesional o el servicio no pertenecen al centro de estética del usuario.");
        }

        ProfesionalServicio profesionalServicio = profesionalServicioMapper.toEntity(dto);
        profesionalServicio.setProfesional(profesional);
        profesionalServicio.setServicio(servicio);
        profesionalServicio.setActive(true);

        ProfesionalServicio saved = profesionalServicioRepository.save(profesionalServicio);
        return profesionalServicioMapper.toResponseDTO(saved);
    }

    @Override
    @Transactional
    public ProfesionalServicioResponseDTO updateProfServicio(Long id, ProfesionalServicioDTO dto, String uid) {
        ProfesionalServicio profesionalServicio = profesionalServicioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ProfesionalServicio", id));

        validateOwnership(profesionalServicio, uid);

        if (dto.getDuracion() != null) {
            profesionalServicio.setDuracion(dto.getDuracion());
        }

        ProfesionalServicio updated = profesionalServicioRepository.save(profesionalServicio);
        return profesionalServicioMapper.toResponseDTO(updated);
    }

    @Override
    @Transactional
    public ProfesionalServicioResponseDTO cambiarEstado(Long id, String uid) {
        ProfesionalServicio profesionalServicio = profesionalServicioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ProfesionalServicio", id));

        validateOwnership(profesionalServicio, uid);

        profesionalServicio.setActive(!profesionalServicio.getActive());
        ProfesionalServicio updated = profesionalServicioRepository.save(profesionalServicio);
        return profesionalServicioMapper.toResponseDTO(updated);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProfesionalServicioResponseDTO> getAllByServicioId(Long servicioId) {
        return profesionalServicioRepository.findByServicio_Id(servicioId).stream()
                .map(profesionalServicioMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProfesionalServicioResponseDTO> getByProfesional(Long profId) {
        return profesionalServicioRepository.findByProfesional_Id(profId).stream()
                .map(profesionalServicioMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void eliminar(Long id, String uid) {
        ProfesionalServicio profesionalServicio = profesionalServicioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ProfesionalServicio", id));

        validateOwnership(profesionalServicio, uid);

        profesionalServicioRepository.delete(profesionalServicio);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProfesionalServicioResponseDTO> listarPorUid(String uid) {
        return profesionalServicioRepository.findByProfesional_CentroDeEstetica_PrestadorDeServicio_Usuario_Uid(uid).stream()
                .map(profesionalServicioMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    private void validateOwnership(ProfesionalServicio profesionalServicio, String uid) {
        String ownerUid = profesionalServicio.getProfesional().getCentroDeEstetica().getPrestadorDeServicio().getUsuario().getUid();
        if (!ownerUid.equals(uid)) {
            throw new BusinessConflictException("No tiene permisos para realizar esta acción sobre esta asignación.");
        }
    }
}
