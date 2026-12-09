package com.codex.biblioteca_api.controller;

import com.codex.biblioteca_api.config.auth.JwtUtils;
import com.codex.biblioteca_api.dto.LibroRequestDTO;
import com.codex.biblioteca_api.dto.LibroResponseDTO;
import com.codex.biblioteca_api.model.CategoriaLibro;
import com.codex.biblioteca_api.model.RegionLibro;
import com.codex.biblioteca_api.service.LibroService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import java.math.BigDecimal;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/libros")
@Tag(name = "Libros")
public class LibroController {

    private final LibroService libroService;

    public LibroController(LibroService libroService) {
        this.libroService = libroService;
    }

    @PostMapping
    @PreAuthorize("hasRole('admin')")
    @Operation(summary = "Crea un libro (requiere rol admin)")
    public ResponseEntity<LibroResponseDTO> crear(@Valid @RequestBody LibroRequestDTO requestDTO) {
        LibroResponseDTO creado = libroService.crear(requestDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    @GetMapping
    @Operation(summary = "Público: lista libros activos con filtros opcionales; admin puede incluir inactivos")
    public ResponseEntity<Page<LibroResponseDTO>> listar(
            @RequestParam(required = false) CategoriaLibro categoria,
            @RequestParam(required = false) RegionLibro region,
            @RequestParam(required = false) String buscar,
            @RequestParam(required = false) BigDecimal precioMin,
            @RequestParam(required = false) BigDecimal precioMax,
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "8") int tamano,
            @RequestParam(defaultValue = "false") boolean incluirInactivos,
            @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(libroService.listar(
                categoria, region, buscar, precioMin, precioMax, pagina, tamano,
                incluirInactivos, JwtUtils.esAdmin(jwt)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Público: obtiene un libro por id")
    public ResponseEntity<LibroResponseDTO> obtenerPorId(@PathVariable String id,
                                                         @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(libroService.obtenerPorId(id, JwtUtils.esAdmin(jwt)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('admin')")
    @Operation(summary = "Actualiza un libro (requiere rol admin)")
    public ResponseEntity<LibroResponseDTO> actualizar(@PathVariable String id,
                                                       @Valid @RequestBody LibroRequestDTO requestDTO) {
        return ResponseEntity.ok(libroService.actualizar(id, requestDTO));
    }

    @PatchMapping("/{id}/activar")
    @PreAuthorize("hasRole('admin')")
    @Operation(summary = "Reactiva un libro (requiere rol admin)")
    public ResponseEntity<LibroResponseDTO> activar(@PathVariable String id) {
        return ResponseEntity.ok(libroService.activar(id));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('admin')")
    @Operation(summary = "Desactiva un libro con borrado lógico (requiere rol admin)")
    public ResponseEntity<Void> eliminar(@PathVariable String id) {
        libroService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}/permanente")
    @PreAuthorize("hasRole('admin')")
    @Operation(summary = "Elimina físicamente un libro (requiere rol admin; no permite libros incluidos en pedidos)")
    public ResponseEntity<Void> eliminarPermanentemente(@PathVariable String id) {
        libroService.eliminarPermanentemente(id);
        return ResponseEntity.noContent().build();
    }
}
