package com.Trackdev.control.Dto;

import com.Trackdev.control.Entity.Enums.EstadoTarea;

import java.math.BigDecimal;

public record MiTareaResponseDTO(
        Long id,
        String nombre,
        Long proyectoId,
        String proyectoNombre,
        String moduloNombre,
        EstadoTarea estado,
        BigDecimal horasEstimadas,
        BigDecimal horasReales,
        BigDecimal porcentajeConsumidoHoras
) {
}