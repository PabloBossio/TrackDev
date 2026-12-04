package com.Trackdev.control.Service;

import com.Trackdev.control.Dto.MiTareaResponseDTO;
import com.Trackdev.control.Dto.TareaRequestDTO;
import com.Trackdev.control.Dto.TareaResponseDTO;
import com.Trackdev.control.Entity.Enums.EstadoProyecto;
import com.Trackdev.control.Entity.Enums.RolUsuario;
import com.Trackdev.control.Entity.Estimacion;
import com.Trackdev.control.Entity.Modulo;
import com.Trackdev.control.Entity.RegistroTiempo;
import com.Trackdev.control.Entity.Tarea;
import com.Trackdev.control.Entity.Usuario;
import com.Trackdev.control.Exception.BusinessRuleException;
import com.Trackdev.control.Exception.ResourceNotFoundException;
import com.Trackdev.control.Mapper.TareaMapper;
import com.Trackdev.control.Repository.EstimacionRepository;
import com.Trackdev.control.Repository.ModuloRepository;
import com.Trackdev.control.Repository.RegistroTiempoRepository;
import com.Trackdev.control.Repository.TareaRepository;
import com.Trackdev.control.Repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class TareaService {

    private final TareaRepository tareaRepository;
    private final ModuloRepository moduloRepository;
    private final EstimacionRepository estimacionRepository;
    private final RegistroTiempoRepository registroTiempoRepository;
    private final UsuarioRepository usuarioRepository;

    public TareaResponseDTO crear(TareaRequestDTO dto) {
        Modulo modulo = buscarModuloConProyectoAbierto(dto.moduloId());
        Usuario usuarioAsignado = buscarOperadorAsignable(dto.usuarioAsignadoId());
        Tarea tarea = TareaMapper.toEntity(dto, modulo, usuarioAsignado);
        tarea = tareaRepository.save(tarea);
        return TareaMapper.toResponseDTO(tarea);
    }

    @Transactional(readOnly = true)
    public List<TareaResponseDTO> listarPorModulo(Long moduloId) {
        if (!moduloRepository.existsById(moduloId)) {
            throw new ResourceNotFoundException("Módulo no encontrado: id=" + moduloId);
        }
        return tareaRepository.findByModuloId(moduloId).stream()
                .map(TareaMapper::toResponseDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public TareaResponseDTO obtenerPorId(Long id) {
        return TareaMapper.toResponseDTO(buscarOLanzar(id));
    }

    public TareaResponseDTO actualizar(Long id, TareaRequestDTO dto) {
        Tarea tarea = buscarOLanzar(id);
        Modulo modulo = buscarModuloConProyectoAbierto(dto.moduloId());
        Usuario usuarioAsignado = buscarOperadorAsignable(dto.usuarioAsignadoId());
        TareaMapper.updateEntity(tarea, dto, modulo, usuarioAsignado);
        return TareaMapper.toResponseDTO(tarea);
    }

    public void eliminar(Long id) {
        Tarea tarea = buscarOLanzar(id);
        if (estimacionRepository.existsByTareaId(id) || registroTiempoRepository.existsByTareaId(id)) {
            throw new BusinessRuleException("No se puede eliminar la tarea porque tiene estimación u horas cargadas");
        }
        tareaRepository.delete(tarea);
    }

    @Transactional(readOnly = true)
    public List<TareaResponseDTO> listarDisponiblesParaCargar() {
        return tareaRepository.findDisponiblesParaCargar().stream()
                .map(TareaMapper::toResponseDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<MiTareaResponseDTO> listarMisTareas() {
        Usuario autenticado = usuarioAutenticado();
        return tareaRepository.findByUsuarioAsignadoId(autenticado.getId()).stream()
                .map(this::toMiTareaResponseDTO)
                .toList();
    }

    private MiTareaResponseDTO toMiTareaResponseDTO(Tarea tarea) {
        BigDecimal horasEstimadas = estimacionRepository.findByTareaId(tarea.getId())
                .map(Estimacion::getHorasEstimadas)
                .orElse(BigDecimal.ZERO);
        BigDecimal horasReales = registroTiempoRepository.findByTareaId(tarea.getId()).stream()
                .map(RegistroTiempo::getHorasTrabajadas)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal porcentaje = horasEstimadas.compareTo(BigDecimal.ZERO) == 0
                ? null
                : horasReales.divide(horasEstimadas, 4, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100))
                .setScale(2, RoundingMode.HALF_UP);

        return new MiTareaResponseDTO(
                tarea.getId(),
                tarea.getNombre(),
                tarea.getModulo().getProyecto().getId(),
                tarea.getModulo().getProyecto().getNombre(),
                tarea.getModulo().getNombre(),
                tarea.getEstado(),
                horasEstimadas,
                horasReales,
                porcentaje
        );
    }

    private Usuario usuarioAutenticado() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario autenticado no encontrado: " + email));
    }

    private Tarea buscarOLanzar(Long id) {
        return tareaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tarea no encontrada: id=" + id));
    }

    private Modulo buscarModuloConProyectoAbierto(Long moduloId) {
        Modulo modulo = moduloRepository.findById(moduloId)
                .orElseThrow(() -> new ResourceNotFoundException("Módulo no encontrado: id=" + moduloId));
        EstadoProyecto estado = modulo.getProyecto().getEstado();
        if (estado == EstadoProyecto.CANCELADO || estado == EstadoProyecto.FINALIZADO) {
            throw new BusinessRuleException("El proyecto del módulo está " + estado + " y no admite cambios");
        }
        return modulo;
    }

    private Usuario buscarOperadorAsignable(Long usuarioAsignadoId) {
        if (usuarioAsignadoId == null) {
            return null;
        }
        Usuario usuario = usuarioRepository.findById(usuarioAsignadoId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado: id=" + usuarioAsignadoId));
        if (!usuario.isActivo()) {
            throw new BusinessRuleException("El usuario " + usuarioAsignadoId + " está dado de baja");
        }
        if (usuario.getRol() != RolUsuario.OPERADOR) {
            throw new BusinessRuleException("Solo se puede asignar una tarea a un operador");
        }
        return usuario;
    }
}