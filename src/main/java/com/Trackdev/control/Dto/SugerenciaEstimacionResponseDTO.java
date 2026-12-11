package com.Trackdev.control.Dto;

import java.math.BigDecimal;

public record SugerenciaEstimacionResponseDTO(
        Long perfilId,
        String perfilNombre,
        int tareasFinalizadasConsideradas,
        boolean historialSuficiente,
        BigDecimal factorPromedio,
        BigDecimal porcentajeDesvioPromedio,
        BigDecimal horasSugeridas,
        String mensaje
) {
}