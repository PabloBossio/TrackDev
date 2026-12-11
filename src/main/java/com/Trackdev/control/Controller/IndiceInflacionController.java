package com.Trackdev.control.Controller;

import com.Trackdev.control.Dto.IndiceInflacionRequestDTO;
import com.Trackdev.control.Dto.IndiceInflacionResponseDTO;
import com.Trackdev.control.Service.IndiceInflacionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/indices-inflacion")
@RequiredArgsConstructor
public class IndiceInflacionController {

    private final IndiceInflacionService indiceInflacionService;

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<IndiceInflacionResponseDTO> crear(@Valid @RequestBody IndiceInflacionRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(indiceInflacionService.crear(dto));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public List<IndiceInflacionResponseDTO> listar() {
        return indiceInflacionService.listar();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public IndiceInflacionResponseDTO actualizar(@PathVariable Long id, @Valid @RequestBody IndiceInflacionRequestDTO dto) {
        return indiceInflacionService.actualizar(id, dto);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        indiceInflacionService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}