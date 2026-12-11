package com.Trackdev.control.Mapper;

import com.Trackdev.control.Dto.IndiceInflacionRequestDTO;
import com.Trackdev.control.Dto.IndiceInflacionResponseDTO;
import com.Trackdev.control.Entity.IndiceInflacion;

public final class IndiceInflacionMapper {

    private IndiceInflacionMapper() {
    }

    public static IndiceInflacion toEntity(IndiceInflacionRequestDTO dto) {
        return IndiceInflacion.builder()
                .anio(dto.anio())
                .mes(dto.mes())
                .porcentajeInflacionMensual(dto.porcentajeInflacionMensual())
                .build();
    }

    public static void updateEntity(IndiceInflacion indice, IndiceInflacionRequestDTO dto) {
        indice.setAnio(dto.anio());
        indice.setMes(dto.mes());
        indice.setPorcentajeInflacionMensual(dto.porcentajeInflacionMensual());
    }

    public static IndiceInflacionResponseDTO toResponseDTO(IndiceInflacion indice) {
        return new IndiceInflacionResponseDTO(
                indice.getId(),
                indice.getAnio(),
                indice.getMes(),
                indice.getPorcentajeInflacionMensual(),
                indice.getCreatedAt(),
                indice.getUpdatedAt()
        );
    }
}