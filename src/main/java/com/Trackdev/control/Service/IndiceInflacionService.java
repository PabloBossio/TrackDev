package com.Trackdev.control.Service;

import com.Trackdev.control.Dto.IndiceInflacionRequestDTO;
import com.Trackdev.control.Dto.IndiceInflacionResponseDTO;
import com.Trackdev.control.Entity.IndiceInflacion;
import com.Trackdev.control.Exception.BusinessRuleException;
import com.Trackdev.control.Exception.ResourceNotFoundException;
import com.Trackdev.control.Mapper.IndiceInflacionMapper;
import com.Trackdev.control.Repository.IndiceInflacionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class IndiceInflacionService {

    private final IndiceInflacionRepository indiceInflacionRepository;

    public IndiceInflacionResponseDTO crear(IndiceInflacionRequestDTO dto) {
        validarNoFuturo(dto.anio(), dto.mes());
        if (indiceInflacionRepository.existsByAnioAndMes(dto.anio(), dto.mes())) {
            throw new BusinessRuleException("Ya existe un índice cargado para " + dto.mes() + "/" + dto.anio());
        }
        IndiceInflacion indice = IndiceInflacionMapper.toEntity(dto);
        indice = indiceInflacionRepository.save(indice);
        return IndiceInflacionMapper.toResponseDTO(indice);
    }

    @Transactional(readOnly = true)
    public List<IndiceInflacionResponseDTO> listar() {
        return indiceInflacionRepository.findAllByOrderByAnioAscMesAsc().stream()
                .map(IndiceInflacionMapper::toResponseDTO)
                .toList();
    }

    public IndiceInflacionResponseDTO actualizar(Long id, IndiceInflacionRequestDTO dto) {
        IndiceInflacion indice = buscarOLanzar(id);
        validarNoFuturo(dto.anio(), dto.mes());
        boolean cambioPeriodo = !indice.getAnio().equals(dto.anio()) || !indice.getMes().equals(dto.mes());
        if (cambioPeriodo && indiceInflacionRepository.existsByAnioAndMes(dto.anio(), dto.mes())) {
            throw new BusinessRuleException("Ya existe un índice cargado para " + dto.mes() + "/" + dto.anio());
        }
        IndiceInflacionMapper.updateEntity(indice, dto);
        return IndiceInflacionMapper.toResponseDTO(indice);
    }

    public void eliminar(Long id) {
        IndiceInflacion indice = buscarOLanzar(id);
        indiceInflacionRepository.delete(indice);
    }

    /**
     * Factor multiplicador acumulado (compuesto) entre el mes en que se incurrió un costo
     * y el mes en que se lo mide contra el presupuesto (mes de cobro). Si falta cargar el
     * índice de algún mes del rango, se asume 0% ese mes (no corta el cálculo).
     */
    @Transactional(readOnly = true)
    public BigDecimal factorAcumulado(YearMonth desde, YearMonth hasta) {
        if (!hasta.isAfter(desde)) {
            return BigDecimal.ONE;
        }
        BigDecimal factor = BigDecimal.ONE;
        YearMonth actual = desde.plusMonths(1);
        while (!actual.isAfter(hasta)) {
            BigDecimal porcentajeMes = indiceInflacionRepository.findByAnioAndMes(actual.getYear(), actual.getMonthValue())
                    .map(IndiceInflacion::getPorcentajeInflacionMensual)
                    .orElse(BigDecimal.ZERO);
            BigDecimal factorMes = BigDecimal.ONE.add(
                    porcentajeMes.divide(BigDecimal.valueOf(100), 6, RoundingMode.HALF_UP));
            factor = factor.multiply(factorMes);
            actual = actual.plusMonths(1);
        }
        return factor;
    }

    /**
     * Lista (como YearMonth) los meses dentro de (desde, hasta] que no tienen índice cargado,
     * para que el reporte de rentabilidad pueda avisar cuáles se asumieron en 0%.
     */
    @Transactional(readOnly = true)
    public List<YearMonth> mesesSinIndice(YearMonth desde, YearMonth hasta) {
        List<YearMonth> faltantes = new ArrayList<>();
        if (!hasta.isAfter(desde)) {
            return faltantes;
        }
        YearMonth actual = desde.plusMonths(1);
        while (!actual.isAfter(hasta)) {
            if (!indiceInflacionRepository.existsByAnioAndMes(actual.getYear(), actual.getMonthValue())) {
                faltantes.add(actual);
            }
            actual = actual.plusMonths(1);
        }
        return faltantes;
    }

    private void validarNoFuturo(Integer anio, Integer mes) {
        YearMonth periodo = YearMonth.of(anio, mes);
        if (periodo.isAfter(YearMonth.now())) {
            throw new BusinessRuleException("No se puede cargar el índice de un mes futuro (" + mes + "/" + anio + ")");
        }
    }

    private IndiceInflacion buscarOLanzar(Long id) {
        return indiceInflacionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Índice de inflación no encontrado: id=" + id));
    }
}