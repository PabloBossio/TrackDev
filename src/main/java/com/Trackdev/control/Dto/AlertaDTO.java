package com.Trackdev.control.Dto;

import java.math.BigDecimal;

public record AlertaDTO(
        String tipo,
        Long id,
        Long proyectoId,
        String nombre,
        String metrica,
        BigDecimal porcentajeConsumido,
        String nivel
) {}