package com.Trackdev.control.Controller;

import com.Trackdev.control.Dto.SugerenciaEstimacionResponseDTO;
import com.Trackdev.control.Service.SugerenciaEstimacionService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/estimaciones")
@RequiredArgsConstructor
public class SugerenciaEstimacionController {

    private final SugerenciaEstimacionService sugerenciaEstimacionService;

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/sugerencia")
    public SugerenciaEstimacionResponseDTO sugerencia(@RequestParam Long perfilId,
                                                      @RequestParam(required = false) BigDecimal horas) {
        return sugerenciaEstimacionService.sugerencia(perfilId, horas);
    }
}