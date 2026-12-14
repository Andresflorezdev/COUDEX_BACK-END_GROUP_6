package com.codex.biblioteca_api.controller;

import com.codex.biblioteca_api.dto.EstadisticasAdminResponse;
import com.codex.biblioteca_api.service.EstadisticasAdminService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/estadisticas")
@Tag(name = "Administración")
public class EstadisticasAdminController {

    private final EstadisticasAdminService estadisticasService;

    public EstadisticasAdminController(EstadisticasAdminService estadisticasService) {
        this.estadisticasService = estadisticasService;
    }

    @GetMapping
    @PreAuthorize("hasRole('admin')")
    @Operation(summary = "Cifras reales del panel: libros, stock, usuarios, pedidos y ventas (requiere rol admin)")
    public EstadisticasAdminResponse obtener() {
        return estadisticasService.obtener();
    }
}
