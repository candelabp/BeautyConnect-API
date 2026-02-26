
package com.example.beautyconnectapi.service.impl;

import com.example.beautyconnectapi.config.mapper.ServicioMapper;
import com.example.beautyconnectapi.exception.BusinessConflictException;
import com.example.beautyconnectapi.exception.ResourceNotFoundException;
import com.example.beautyconnectapi.model.dto.servicio.ServicioDTO;
import com.example.beautyconnectapi.model.dto.servicio.ServicioResponseDTO;
import com.example.beautyconnectapi.model.entity.CentroDeEstetica;
import com.example.beautyconnectapi.model.entity.Servicio;
import com.example.beautyconnectapi.repository.CentroDeEsteticaRepository;
import com.example.beautyconnectapi.repository.ServicioRepository;
import com.example.beautyconnectapi.service.ServicioService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ServicioServiceImpl implements ServicioService {
    private final ServicioRepository servicioRepository;
    private final ServicioMapper servicioMapper;
    private final CentroDeEsteticaRepository centroDeEsteticaRepository;

    public ServicioServiceImpl(ServicioRepository servicioRepository, ServicioMapper servicioMapper, CentroDeEsteticaRepository centroDeEsteticaRepository) {
        this.servicioRepository = servicioRepository;
        this.servicioMapper = servicioMapper;
        this.centroDeEsteticaRepository = centroDeEsteticaRepository;
    }

    @Override
    @Transactional
    public ServicioResponseDTO crear(ServicioDTO dto, String uid) {
        CentroDeEstetica centroDeEstetica = centroDeEsteticaRepository.findByPrestadorDeServicioUsuarioUid(uid)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró un centro de estética para el usuario actual."));

        Servicio servicio = servicioMapper.toEntity(dto);
        servicio.setCentroDeEstetica(centroDeEstetica);
        servicio.setActive(true); // Services are active by default

        Servicio saved = servicioRepository.save(servicio);
        return servicioMapper.toResponseDTO(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ServicioResponseDTO> getAllServicios() {
        List<Servicio> servicios = servicioRepository.findAll();
        return servicios.stream()
                .map(servicioMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public ServicioResponseDTO getServicioById(Long servicioId) {
        Servicio servicio = servicioRepository.findById(servicioId)
                .orElseThrow(() -> new ResourceNotFoundException("Servicio", servicioId));
        return servicioMapper.toResponseDTO(servicio);
    }

    @Override
    @Transactional
    public ServicioResponseDTO updateServicio(Long servicioId, ServicioDTO servicioDto, String uid) {
        Servicio servicio = servicioRepository.findById(servicioId)
                .orElseThrow(() -> new ResourceNotFoundException("Servicio", servicioId));

        validateOwnership(servicio, uid);

        if (servicioDto.getPrecio() != null) {
            servicio.setPrecio(servicioDto.getPrecio());
        }
        if (servicioDto.getTipoDeServicio() != null && !servicioDto.getTipoDeServicio().isBlank()) {
            servicio.setTipoDeServicio(servicioDto.getTipoDeServicio());
        }
        if (servicioDto.getDescripcion() != null && !servicioDto.getDescripcion().isBlank()) {
            servicio.setDescripcion(servicioDto.getDescripcion());
        }
        if (servicioDto.getTitulo() != null && !servicioDto.getTitulo().isBlank()) {
            servicio.setTitulo(servicioDto.getTitulo());
        }

        Servicio updatedServicio = servicioRepository.save(servicio);
        return servicioMapper.toResponseDTO(updatedServicio);
    }

    @Override
    @Transactional
    public void deleteServicio(Long servicioId, String uid) {
        Servicio servicio = servicioRepository.findById(servicioId)
                .orElseThrow(() -> new ResourceNotFoundException("Servicio", servicioId));

        validateOwnership(servicio, uid);

        servicio.setActive(!servicio.getActive()); // Soft delete
        servicioRepository.save(servicio);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ServicioResponseDTO> obtenerServiciosPorCentroId(Long centroDeEsteticaId) {
        if (!centroDeEsteticaRepository.existsById(centroDeEsteticaId)) {
            throw new ResourceNotFoundException("CentroDeEstetica", centroDeEsteticaId);
        }
        List<Servicio> servicios = servicioRepository.getByCentroDeEsteticaId(centroDeEsteticaId);
        return servicios.stream()
                .map(servicioMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ServicioResponseDTO> listarPorUid(String uid) {
        List<Servicio> servicios = servicioRepository.findByCentroDeEsteticaPrestadorDeServicioUsuarioUid(uid);
        return servicios.stream()
                .map(servicioMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    private void validateOwnership(Servicio servicio, String uid) {
        String ownerUid = servicio.getCentroDeEstetica().getPrestadorDeServicio().getUsuario().getUid();
        if (!ownerUid.equals(uid)) {
            throw new BusinessConflictException("No tiene permisos para realizar esta acción sobre este servicio.");
        }
    }
}
