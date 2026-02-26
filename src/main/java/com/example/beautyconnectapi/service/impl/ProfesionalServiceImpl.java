
package com.example.beautyconnectapi.service.impl;

import com.example.beautyconnectapi.config.mapper.ProfesionalMapper;
import com.example.beautyconnectapi.exception.BusinessConflictException;
import com.example.beautyconnectapi.exception.ResourceNotFoundException;
import com.example.beautyconnectapi.model.dto.profesional.ProfesionalDTO;
import com.example.beautyconnectapi.model.dto.profesional.ProfesionalResponseDTO;
import com.example.beautyconnectapi.model.entity.CentroDeEstetica;
import com.example.beautyconnectapi.model.entity.Profesional;
import com.example.beautyconnectapi.repository.CentroDeEsteticaRepository;
import com.example.beautyconnectapi.repository.ProfesionalRepository;
import com.example.beautyconnectapi.service.ProfesionalService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProfesionalServiceImpl implements ProfesionalService {
    private final ProfesionalRepository profesionalRepository;
    private final ProfesionalMapper profesionalMapper;
    private final CentroDeEsteticaRepository centroDeEsteticaRepository;

    public ProfesionalServiceImpl(ProfesionalRepository profesionalRepository, ProfesionalMapper profesionalMapper, CentroDeEsteticaRepository centroDeEsteticaRepository) {
        this.profesionalRepository = profesionalRepository;
        this.profesionalMapper = profesionalMapper;
        this.centroDeEsteticaRepository = centroDeEsteticaRepository;
    }

    @Override
    @Transactional
    public ProfesionalResponseDTO crear(ProfesionalDTO dto, String uid) {
        CentroDeEstetica centroDeEstetica = centroDeEsteticaRepository.findByPrestadorDeServicioUsuarioUid(uid)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró un centro de estética para el usuario actual."));

        Profesional profesional = profesionalMapper.toEntity(dto);
        profesional.setCentroDeEstetica(centroDeEstetica);
        profesional.setActive(true); // Professionals are active by default when created

        Profesional saved = profesionalRepository.save(profesional);
        return profesionalMapper.toResponseDTO(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public ProfesionalResponseDTO getProfesionalById(Long profesionalId) {
        Profesional profesional = profesionalRepository.findById(profesionalId)
                .orElseThrow(() -> new ResourceNotFoundException("Profesional", profesionalId));
        return profesionalMapper.toResponseDTO(profesional);
    }

    @Override
    @Transactional
    public ProfesionalResponseDTO updateProfesional(Long profesionalId, ProfesionalDTO profesionalDto, String uid) {
        Profesional profesional = profesionalRepository.findById(profesionalId)
                .orElseThrow(() -> new ResourceNotFoundException("Profesional", profesionalId));

        validateOwnership(profesional, uid);

        if (profesionalDto.getNombre() != null && !profesionalDto.getNombre().isBlank()) {
            profesional.setNombre(profesionalDto.getNombre());
        }
        if (profesionalDto.getApellido() != null && !profesionalDto.getApellido().isBlank()) {
            profesional.setApellido(profesionalDto.getApellido());
        }
        if (profesionalDto.getContacto() != null && !profesionalDto.getContacto().isBlank()) {
            profesional.setContacto(profesionalDto.getContacto());
        }

        Profesional updatedProfesional = profesionalRepository.save(profesional);
        return profesionalMapper.toResponseDTO(updatedProfesional);
    }

    @Override
    @Transactional
    public void deleteProfesional(Long profesionalId, String uid) {
        Profesional profesional = profesionalRepository.findById(profesionalId)
                .orElseThrow(() -> new ResourceNotFoundException("Profesional", profesionalId));

        validateOwnership(profesional, uid);

        profesional.setActive(!profesional.getActive()); // Soft delete
        profesionalRepository.save(profesional);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProfesionalResponseDTO> getAllProfesionalesByCentro(Long centroId) {
        if (!centroDeEsteticaRepository.existsById(centroId)) {
            throw new ResourceNotFoundException("CentroDeEstetica", centroId);
        }
        List<Profesional> profesionales = profesionalRepository.findByCentroDeEsteticaId(centroId);
        return profesionales.stream()
                .map(profesionalMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProfesionalResponseDTO> listarPorUid(String uid) {
        List<Profesional> profesionales = profesionalRepository.findByCentroDeEsteticaPrestadorDeServicioUsuarioUid(uid);
        return profesionales.stream()
                .map(profesionalMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    private void validateOwnership(Profesional profesional, String uid) {
        String ownerUid = profesional.getCentroDeEstetica().getPrestadorDeServicio().getUsuario().getUid();
        if (!ownerUid.equals(uid)) {
            throw new BusinessConflictException("No tiene permisos para realizar esta acción sobre este profesional.");
        }
    }
}
