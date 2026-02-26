
package com.example.beautyconnectapi.service.impl;

import com.example.beautyconnectapi.config.mapper.TurnoMapper;
import com.example.beautyconnectapi.exception.BusinessConflictException;
import com.example.beautyconnectapi.exception.ResourceNotFoundException;
import com.example.beautyconnectapi.model.dto.turno.TurnoDTO;
import com.example.beautyconnectapi.model.dto.turno.TurnoResponseDTO;
import com.example.beautyconnectapi.model.entity.*;
import com.example.beautyconnectapi.model.enums.EstadoTurno;
import com.example.beautyconnectapi.model.enums.Rol;
import com.example.beautyconnectapi.repository.*;
import com.example.beautyconnectapi.service.EmailService;
import com.example.beautyconnectapi.service.TurnoService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class TurnoServiceImpl implements TurnoService {

    private final TurnoRepository turnoRepository;
    private final TurnoMapper turnoMapper;
    private final ClienteRepository clienteRepository;
    private final DisponibilidadRepository disponibilidadRepository;
    private final CentroDeEsteticaRepository centroDeEsteticaRepository;
    private final UsuarioRepository usuarioRepository;
    private final EmailService emailService;

    public TurnoServiceImpl(TurnoRepository turnoRepository, TurnoMapper turnoMapper, ClienteRepository clienteRepository, DisponibilidadRepository disponibilidadRepository, CentroDeEsteticaRepository centroDeEsteticaRepository, UsuarioRepository usuarioRepository, EmailService emailService) {
        this.turnoRepository = turnoRepository;
        this.turnoMapper = turnoMapper;
        this.clienteRepository = clienteRepository;
        this.disponibilidadRepository = disponibilidadRepository;
        this.centroDeEsteticaRepository = centroDeEsteticaRepository;
        this.usuarioRepository = usuarioRepository;
        this.emailService = emailService;
    }

    @Override
    @Transactional
    public TurnoResponseDTO crear(TurnoDTO dto, String uid) {
        Cliente cliente = clienteRepository.findByUsuarioUid(uid)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado para el usuario actual"));

        Disponibilidad disponibilidad = disponibilidadRepository.findById(dto.getDisponibilidadId())
                .orElseThrow(() -> new ResourceNotFoundException("Disponibilidad", dto.getDisponibilidadId()));

        if (!disponibilidad.getActive()) {
            throw new BusinessConflictException("El horario seleccionado ya no está disponible.");
        }

        ProfesionalServicio profesionalServicio = disponibilidad.getProfesionalServicio();
        CentroDeEstetica centro = profesionalServicio.getProfesional().getCentroDeEstetica();

        Turno turno = new Turno();
        turno.setCliente(cliente);
        turno.setProfesionalServicio(profesionalServicio);
        turno.setCentroDeEstetica(centro);
        turno.setFecha(disponibilidad.getFecha());
        turno.setHora(disponibilidad.getHoraInicio());
        turno.setEstado(EstadoTurno.PENDIENTE);
        turno.setDisponibilidad(disponibilidad);

        disponibilidad.setActive(false);
        disponibilidadRepository.save(disponibilidad);

        Turno savedTurno = turnoRepository.save(turno);

        // Email logic...

        return turnoMapper.toResponseDTO(savedTurno);
    }

    @Override
    @Transactional(readOnly = true)
    public TurnoResponseDTO obtenerPorId(Long id) {
        return turnoRepository.findById(id)
                .map(turnoMapper::toResponseDTO)
                .orElseThrow(() -> new ResourceNotFoundException("Turno", id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<TurnoResponseDTO> listarPorCliente(String uid) {
        return turnoRepository.findByClienteUsuarioUid(uid).stream()
                .map(turnoMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<TurnoResponseDTO> obtenerPorCentro(String uid) {
        return turnoRepository.findByCentroDeEstetica_PrestadorDeServicio_Usuario_Uid(uid).stream()
                .map(turnoMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public TurnoResponseDTO cambiarEstado(Long turnoId, EstadoTurno nuevoEstado, String uid) {
        Turno turno = turnoRepository.findById(turnoId)
                .orElseThrow(() -> new ResourceNotFoundException("Turno", turnoId));
        Usuario usuario = usuarioRepository.findByUid(uid)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));

        if (usuario.getRol() == Rol.CLIENTE) {
            if (!turno.getCliente().getUsuario().getUid().equals(uid)) {
                throw new BusinessConflictException("No tiene permiso para modificar este turno.");
            }
            if (nuevoEstado != EstadoTurno.CANCELADO) {
                throw new BusinessConflictException("Como cliente, solo puede cancelar un turno.");
            }
        } else if (usuario.getRol() == Rol.PRESTADOR_DE_SERVICIO) {
            if (!turno.getCentroDeEstetica().getPrestadorDeServicio().getUsuario().getUid().equals(uid)) {
                throw new BusinessConflictException("Este turno no pertenece a su centro de estética.");
            }
        }

        if (nuevoEstado == EstadoTurno.CANCELADO) {
            Disponibilidad disponibilidad = turno.getDisponibilidad();
            if (disponibilidad != null) {
                disponibilidad.setActive(true);
                disponibilidadRepository.save(disponibilidad);
            }
            // email logic for cancellation
        }

        turno.setEstado(nuevoEstado);
        Turno updatedTurno = turnoRepository.save(turno);
        return turnoMapper.toResponseDTO(updatedTurno);
    }

    @Override
    @Transactional(readOnly = true)
    public Long contarTurnosPorDia(LocalDate fecha, String uid) {
        CentroDeEstetica centro = centroDeEsteticaRepository.findByPrestadorDeServicioUsuarioUid(uid)
                .orElseThrow(() -> new ResourceNotFoundException("Centro de estética no encontrado para el usuario actual"));
        return turnoRepository.countByFechaAndCentroDeEsteticaId(fecha, centro.getId());
    }

    @Override
    @Transactional(readOnly = true)
    public Long contarTurnosPorSemana(LocalDate fecha, String uid) {
        CentroDeEstetica centro = centroDeEsteticaRepository.findByPrestadorDeServicioUsuarioUid(uid)
                .orElseThrow(() -> new ResourceNotFoundException("Centro de estética no encontrado para el usuario actual"));
        LocalDate inicioSemana = fecha.with(DayOfWeek.MONDAY);
        LocalDate finSemana = fecha.with(DayOfWeek.SUNDAY);
        return turnoRepository.countByFechaBetweenAndCentroDeEsteticaId(inicioSemana, finSemana, centro.getId());
    }
}
