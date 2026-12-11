package com.Trackdev.control.Dto;

import com.Trackdev.control.Entity.Enums.EstadoProyecto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record ProyectoResponseDTO(
        Long id,
        String nombre,
        String descripcion,
        ClienteResumenDTO cliente,
        LocalDate fechaInicio,
        LocalDate fechaFinEstimada,
        LocalDate fechaFinReal,
        EstadoProyecto estado,
        BigDecimal presupuestoVenta,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}