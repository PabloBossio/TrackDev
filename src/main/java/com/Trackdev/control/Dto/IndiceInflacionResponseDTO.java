package com.Trackdev.control.Dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record IndiceInflacionResponseDTO(
        Long id,
        Integer anio,
        Integer mes,
        BigDecimal porcentajeInflacionMensual,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}