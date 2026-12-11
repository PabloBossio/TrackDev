package com.Trackdev.control.Dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record RentabilidadResponseDTO(
        Long proyectoId,
        String nombreProyecto,
        BigDecimal presupuestoVenta,
        BigDecimal horasEstimadas,
        BigDecimal costoEstimado,
        BigDecimal rentabilidadEstimada,
        BigDecimal margenEstimadoPorcentaje,
        BigDecimal horasReales,
        BigDecimal costoReal,
        BigDecimal rentabilidadReal,
        BigDecimal margenRealPorcentaje,
        LocalDate mesDeCobroUtilizado,
        BigDecimal costoRealAjustadoPorInflacion,
        BigDecimal rentabilidadAjustadaPorInflacion,
        BigDecimal margenAjustadoPorcentaje,
        BigDecimal diferenciaPorInflacion,
        BigDecimal porcentajeGananciaPerdidaPorInflacion,
        List<String> mesesSinIndiceCargado
) {
}