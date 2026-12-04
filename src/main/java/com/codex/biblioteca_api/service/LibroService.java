package com.codex.biblioteca_api.service;

import com.codex.biblioteca_api.dto.LibroRequestDTO;
import com.codex.biblioteca_api.dto.LibroResponseDTO;
import com.codex.biblioteca_api.exception.RecursoNoEncontradoException;
import com.codex.biblioteca_api.model.CategoriaLibro;
import com.codex.biblioteca_api.model.Libro;
import com.codex.biblioteca_api.model.RegionLibro;
import com.codex.biblioteca_api.repository.LibroRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class LibroService {

    private final LibroRepository libroRepository;

    public LibroService(LibroRepository libroRepository) {
        this.libroRepository = libroRepository;
    }

    public LibroResponseDTO crear(LibroRequestDTO requestDTO) {
        // El id lo asigna quien crea el libro, así que hay que validarlo a mano.
        String id = requestDTO.getIdLibro();
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("El id del libro es obligatorio");
        }
        if (id.length() > 10) {
            throw new IllegalArgumentException("El id del libro no puede superar 10 caracteres");
        }
        // Si no se revisa, save() actualizaría el libro existente en vez de dar error.
        if (libroRepository.existsById(id)) {
            throw new IllegalArgumentException("Ya existe un libro con id: " + id);
        }

        Libro libro = new Libro();
        libro.setIdLibro(id);
        mapearRequestAEntidad(requestDTO, libro);

        Libro guardado = libroRepository.save(libro);
        return mapearEntidadAResponse(guardado);
    }

    // Lista solo libros activos. Los filtros son opcionales:
    // categoria y region se filtran en la base de datos; "buscar" mira título o autor.
    @Transactional(readOnly = true)
    public List<LibroResponseDTO> listar(CategoriaLibro categoria, RegionLibro region, String buscar) {
        List<Libro> libros;

        if (categoria != null && region != null) {
            libros = libroRepository.findByCategoriaAndRegionAndActivoTrue(categoria, region);
        } else if (categoria != null) {
            libros = libroRepository.findByCategoriaAndActivoTrue(categoria);
        } else if (region != null) {
            libros = libroRepository.findByRegionAndActivoTrue(region);
        } else {
            libros = libroRepository.findByActivoTrue();
        }

        String texto = (buscar == null) ? "" : buscar.trim().toLowerCase();

        List<LibroResponseDTO> respuesta = new ArrayList<>();
        for (Libro libro : libros) {
            boolean coincide = texto.isEmpty()
                    || libro.getTitulo().toLowerCase().contains(texto)
                    || libro.getAutor().toLowerCase().contains(texto);
            if (coincide) {
                respuesta.add(mapearEntidadAResponse(libro));
            }
        }
        return respuesta;
    }

    @Transactional(readOnly = true)
    public LibroResponseDTO obtenerPorId(String id) {
        return mapearEntidadAResponse(buscarEntidadPorId(id));
    }

    public LibroResponseDTO actualizar(String id, LibroRequestDTO requestDTO) {
        Libro libro = buscarEntidadPorId(id);
        mapearRequestAEntidad(requestDTO, libro);
        Libro guardado = libroRepository.save(libro);
        return mapearEntidadAResponse(guardado);
    }

    // Borrado lógico: el libro queda con activo = false en vez de borrarse.
    // Así no se rompen los pedidos antiguos que lo referencian en detalle_pedido.
    public void eliminar(String id) {
        Libro libro = buscarEntidadPorId(id);
        libro.setActivo(false);
        libroRepository.save(libro);
    }

    // ---- Métodos privados de apoyo ----

    private Libro buscarEntidadPorId(String id) {
        return libroRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Libro no encontrado con id: " + id));
    }

    private void mapearRequestAEntidad(LibroRequestDTO dto, Libro libro) {
        libro.setTitulo(dto.getTitulo());
        libro.setAutor(dto.getAutor());
        libro.setDescripcion(dto.getDescripcion());
        libro.setEditorial(dto.getEditorial());
        libro.setFechaPublicacion(dto.getFechaPublicacion());
        libro.setCategoria(dto.getCategoria());
        libro.setRegion(dto.getRegion());
        libro.setPrecio(dto.getPrecio());
        libro.setStock(dto.getStock());
        libro.setImagenUrl(dto.getImagenUrl());
        if (dto.getActivo() != null) {
            libro.setActivo(dto.getActivo());
        }
    }

    private LibroResponseDTO mapearEntidadAResponse(Libro libro) {
        LibroResponseDTO dto = new LibroResponseDTO();
        dto.setIdLibro(libro.getIdLibro());
        dto.setTitulo(libro.getTitulo());
        dto.setAutor(libro.getAutor());
        dto.setDescripcion(libro.getDescripcion());
        dto.setEditorial(libro.getEditorial());
        dto.setFechaPublicacion(libro.getFechaPublicacion());
        dto.setCategoria(libro.getCategoria());
        dto.setRegion(libro.getRegion());
        dto.setPrecio(libro.getPrecio());
        dto.setStock(libro.getStock());
        dto.setImagenUrl(libro.getImagenUrl());
        dto.setActivo(libro.getActivo());
        return dto;
    }
}
