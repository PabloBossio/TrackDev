package com.Trackdev.control.Service;

import com.Trackdev.control.Dto.SugerenciaEstimacionResponseDTO;
import com.Trackdev.control.Entity.Enums.EstadoTarea;
import com.Trackdev.control.Entity.Estimacion;
import com.Trackdev.control.Entity.PerfilDesarrollador;
import com.Trackdev.control.Entity.RegistroTiempo;
import com.Trackdev.control.Exception.ResourceNotFoundException;
import com.Trackdev.control.Repository.EstimacionRepository;
import com.Trackdev.control.Repository.PerfilDesarrolladorRepository;
import com.Trackdev.control.Repository.RegistroTiempoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SugerenciaEstimacionService {

    private static final int MINIMO_TAREAS_PARA_HISTORIAL = 3;

    private final EstimacionRepository estimacionRepository;
    private final RegistroTiempoRepository registroTiempoRepository;
    private final PerfilDesarrolladorRepository perfilRepository;

    public SugerenciaEstimacionResponseDTO sugerencia(Long perfilId, BigDecimal horas) {
        PerfilDesarrollador perfil = perfilRepository.findById(perfilId)
                .orElseThrow(() -> new ResourceNotFoundException("Perfil no encontrado: id=" + perfilId));

        List<Estimacion> estimacionesFinalizadas =
                estimacionRepository.findPorPerfilYEstadoTarea(perfilId, EstadoTarea.FINALIZADA);

        // Una tarea FINALIZADA sin horas reales cargadas no aporta un dato real de desvío:
        // se excluye del historial en vez de contar como "-100%".
        List<BigDecimal> ratios = estimacionesFinalizadas.stream()
                .map(e -> {
                    BigDecimal horasReales = registroTiempoRepository.findByTareaId(e.getTarea().getId()).stream()
                            .map(RegistroTiempo::getHorasTrabajadas)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    if (horasReales.compareTo(BigDecimal.ZERO) == 0) {
                        return null;
                    }
                    return horasReales.divide(e.getHorasEstimadas(), 6, RoundingMode.HALF_UP);
                })
                .filter(Objects::nonNull)
                .toList();

        int cantidad = ratios.size();

        if (cantidad < MINIMO_TAREAS_PARA_HISTORIAL) {
            return new SugerenciaEstimacionResponseDTO(
                    perfilId, perfil.getNombre(), cantidad, false, null, null, null,
                    "No hay historial suficiente para el perfil '" + perfil.getNombre()
                            + "' (se necesitan al menos " + MINIMO_TAREAS_PARA_HISTORIAL + " tareas finalizadas con horas cargadas, hay " + cantidad + ")"
            );
        }

        BigDecimal factorPromedio = ratios.stream()
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(BigDecimal.valueOf(cantidad), 6, RoundingMode.HALF_UP);

        BigDecimal porcentajeDesvioPromedio = factorPromedio.subtract(BigDecimal.ONE)
                .multiply(BigDecimal.valueOf(100))
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal horasSugeridas = horas != null
                ? horas.multiply(factorPromedio).setScale(2, RoundingMode.HALF_UP)
                : null;

        String signo = porcentajeDesvioPromedio.signum() >= 0 ? "más" : "menos";
        String mensaje = "Historial de " + perfil.getNombre() + ": usan en promedio un "
                + porcentajeDesvioPromedio.abs() + "% " + signo + " de lo estimado (" + cantidad + " tareas)"
                + (horasSugeridas != null ? ". Sugerido: " + horasSugeridas + " h" : "");

        return new SugerenciaEstimacionResponseDTO(
                perfilId,
                perfil.getNombre(),
                cantidad,
                true,
                factorPromedio.setScale(2, RoundingMode.HALF_UP),
                porcentajeDesvioPromedio,
                horasSugeridas,
                mensaje
        );
    }
}