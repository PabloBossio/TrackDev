package com.Trackdev.control.Dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record IndiceInflacionRequestDTO(
        @NotNull @Min(2000) @Max(2100) Integer anio,
        @NotNull @Min(1) @Max(12) Integer mes,
        @NotNull @DecimalMin(value = "-20.0") @DecimalMax(value = "50.0") BigDecimal porcentajeInflacionMensual
) {
}