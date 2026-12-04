package com.codex.biblioteca_api.controller;

import com.codex.biblioteca_api.dto.LibroRequestDTO;
import com.codex.biblioteca_api.dto.LibroResponseDTO;
import com.codex.biblioteca_api.model.CategoriaLibro;
import com.codex.biblioteca_api.model.RegionLibro;
import com.codex.biblioteca_api.service.LibroService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/libros")
@Tag(name = "Libros")
public class LibroController {

    private final LibroService libroService;

    public LibroController(LibroService libroService) {
        this.libroService = libroService;
    }

    // POST /api/libros  -> 201 Created
    @PostMapping
    public ResponseEntity<LibroResponseDTO> crear(@Valid @RequestBody LibroRequestDTO requestDTO) {
        LibroResponseDTO creado = libroService.crear(requestDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    // GET /api/libros                       -> todos los activos
    // GET /api/libros?categoria=Realismo_mágico
    // GET /api/libros?region=Caribe
    // GET /api/libros?buscar=garcía         -> busca en título o autor
    @GetMapping
    public ResponseEntity<List<LibroResponseDTO>> listar(
            @RequestParam(required = false) CategoriaLibro categoria,
            @RequestParam(required = false) RegionLibro region,
            @RequestParam(required = false) String buscar) {
        return ResponseEntity.ok(libroService.listar(categoria, region, buscar));
    }

    // GET /api/libros/{id}  -> 200 o 404
    @GetMapping("/{id}")
    public ResponseEntity<LibroResponseDTO> obtenerPorId(@PathVariable String id) {
        return ResponseEntity.ok(libroService.obtenerPorId(id));
    }

    // PUT /api/libros/{id}  -> 200 o 404
    @PutMapping("/{id}")
    public ResponseEntity<LibroResponseDTO> actualizar(@PathVariable String id,
                                                       @Valid @RequestBody LibroRequestDTO requestDTO) {
        return ResponseEntity.ok(libroService.actualizar(id, requestDTO));
    }

    // DELETE /api/libros/{id}  -> 204 (borrado lógico: activo = false) o 404
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable String id) {
        libroService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
