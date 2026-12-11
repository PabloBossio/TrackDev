package com.Trackdev.control.Service;

import com.Trackdev.control.Dto.RentabilidadResponseDTO;
import com.Trackdev.control.Entity.Proyecto;
import com.Trackdev.control.Entity.RegistroTiempo;
import com.Trackdev.control.Exception.ResourceNotFoundException;
import com.Trackdev.control.Repository.EstimacionRepository;
import com.Trackdev.control.Repository.ProyectoRepository;
import com.Trackdev.control.Repository.RegistroTiempoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RentabilidadService {

    private final ProyectoRepository proyectoRepository;
    private final EstimacionRepository estimacionRepository;
    private final RegistroTiempoRepository registroTiempoRepository;
    private final IndiceInflacionService indiceInflacionService;

    public RentabilidadResponseDTO calcular(Long proyectoId) {
        Proyecto proyecto = proyectoRepository.findById(proyectoId)
                .orElseThrow(() -> new ResourceNotFoundException("Proyecto no encontrado: id=" + proyectoId));

        BigDecimal presupuesto = proyecto.getPresupuestoVenta() != null
                ? proyecto.getPresupuestoVenta()
                : BigDecimal.ZERO;

        BigDecimal horasEstimadas = estimacionRepository.sumHorasEstimadasPorProyecto(proyectoId);
        BigDecimal costoEstimado = estimacionRepository.sumCostoEstimadoPorProyecto(proyectoId);
        BigDecimal horasReales = registroTiempoRepository.sumHorasTrabajadasPorProyecto(proyectoId);
        BigDecimal costoReal = registroTiempoRepository.sumCostoRealPorProyecto(proyectoId);

        BigDecimal rentabilidadEstimada = presupuesto.subtract(costoEstimado);
        BigDecimal rentabilidadReal = presupuesto.subtract(costoReal);

        LocalDate mesDeCobro = proyecto.getFechaFinReal() != null ? proyecto.getFechaFinReal() : LocalDate.now();
        YearMonth yearMonthCobro = YearMonth.from(mesDeCobro);

        List<RegistroTiempo> registros = registroTiempoRepository.findByProyectoId(proyectoId);

        BigDecimal costoRealAjustado = registros.stream()
                .map(r -> {
                    YearMonth mesCosto = YearMonth.from(r.getFecha());
                    BigDecimal factor = indiceInflacionService.factorAcumulado(mesCosto, yearMonthCobro);
                    return r.getCostoReal().multiply(factor);
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);

        List<String> mesesSinIndiceCargado = registros.stream()
                .map(r -> YearMonth.from(r.getFecha()))
                .min(YearMonth::compareTo)
                .map(minMes -> indiceInflacionService.mesesSinIndice(minMes, yearMonthCobro))
                .orElse(List.of())
                .stream()
                .map(YearMonth::toString)
                .toList();

        BigDecimal rentabilidadAjustada = presupuesto.subtract(costoRealAjustado);
        BigDecimal diferenciaPorInflacion = rentabilidadReal.subtract(rentabilidadAjustada);
        BigDecimal porcentajePerdido = calcularPorcentajePerdido(diferenciaPorInflacion, rentabilidadReal);

        return new RentabilidadResponseDTO(
                proyecto.getId(),
                proyecto.getNombre(),
                presupuesto,
                horasEstimadas,
                costoEstimado,
                rentabilidadEstimada,
                calcularMargen(rentabilidadEstimada, presupuesto),
                horasReales,
                costoReal,
                rentabilidadReal,
                calcularMargen(rentabilidadReal, presupuesto),
                mesDeCobro,
                costoRealAjustado,
                rentabilidadAjustada,
                calcularMargen(rentabilidadAjustada, presupuesto),
                diferenciaPorInflacion,
                porcentajePerdido,
                mesesSinIndiceCargado
        );
    }

    private BigDecimal calcularMargen(BigDecimal rentabilidad, BigDecimal presupuesto) {
        if (presupuesto.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        return rentabilidad
                .divide(presupuesto, 4, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100))
                .setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal calcularPorcentajePerdido(BigDecimal diferencia, BigDecimal rentabilidadReal) {
        if (rentabilidadReal.compareTo(BigDecimal.ZERO) <= 0) {
            return null;
        }
        return diferencia
                .divide(rentabilidadReal, 4, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100))
                .setScale(2, RoundingMode.HALF_UP);
    }
}