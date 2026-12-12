package com.codex.biblioteca_api.service;

import com.codex.biblioteca_api.dto.LibroRequestDTO;
import com.codex.biblioteca_api.dto.LibroResponseDTO;
import com.codex.biblioteca_api.exception.RecursoNoEncontradoException;
import com.codex.biblioteca_api.model.CategoriaLibro;
import com.codex.biblioteca_api.model.Libro;
import com.codex.biblioteca_api.model.RegionLibro;
import com.codex.biblioteca_api.repository.LibroRepository;
import com.codex.biblioteca_api.repository.DetallePedidoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.time.LocalDate;
import jakarta.persistence.criteria.Predicate;

@Service
@Transactional
public class LibroService {

    private final LibroRepository libroRepository;
    private final DetallePedidoRepository detallePedidoRepository;

    public LibroService(LibroRepository libroRepository, DetallePedidoRepository detallePedidoRepository) {
        this.libroRepository = libroRepository;
        this.detallePedidoRepository = detallePedidoRepository;
    }

    public LibroResponseDTO crear(LibroRequestDTO requestDTO) {
        if (requestDTO.getImagenUrl() == null || requestDTO.getImagenUrl().isBlank()) {
            throw new IllegalArgumentException("La imagen del libro es obligatoria");
        }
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
    public Page<LibroResponseDTO> listar(CategoriaLibro categoria,
                                         RegionLibro region,
                                         String buscar,
                                         BigDecimal precioMin,
                                         BigDecimal precioMax,
                                         int pagina,
                                         int tamano,
                                         boolean incluirInactivos,
                                         boolean esAdmin) {
        if (pagina < 0 || tamano < 1 || tamano > 100) {
            throw new IllegalArgumentException("La página debe ser >= 0 y el tamaño debe estar entre 1 y 100");
        }
        if (precioMin != null && precioMin.compareTo(BigDecimal.ZERO) < 0
                || precioMax != null && precioMax.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Los precios mínimos y máximos no pueden ser negativos");
        }
        if (precioMin != null && precioMax != null && precioMin.compareTo(precioMax) > 0) {
            throw new IllegalArgumentException("El precio mínimo no puede superar al máximo");
        }

        boolean verTodos = esAdmin && incluirInactivos;
        String texto;
        if (buscar == null) {
            texto = "";
        } else {
            texto = buscar.trim().toLowerCase();
        }
        Specification<Libro> filtros = (root, query, criteriaBuilder) -> {
            List<Predicate> condiciones = new ArrayList<>();
            if (!verTodos) {
                condiciones.add(criteriaBuilder.isTrue(root.get("activo")));
            }
            if (categoria != null) {
                condiciones.add(criteriaBuilder.equal(root.get("categoria"), categoria));
            }
            if (region != null) {
                condiciones.add(criteriaBuilder.equal(root.get("region"), region));
            }
            if (precioMin != null) {
                condiciones.add(criteriaBuilder.greaterThanOrEqualTo(root.<BigDecimal>get("precio"), precioMin));
            }
            if (precioMax != null) {
                condiciones.add(criteriaBuilder.lessThanOrEqualTo(root.<BigDecimal>get("precio"), precioMax));
            }
            if (!texto.isBlank()) {
                String patron = "%" + texto + "%";
                condiciones.add(criteriaBuilder.or(
                        criteriaBuilder.like(criteriaBuilder.lower(root.<String>get("titulo")), patron),
                        criteriaBuilder.like(criteriaBuilder.lower(root.<String>get("autor")), patron)));
            }
            return criteriaBuilder.and(condiciones.toArray(new Predicate[0]));
        };
        Pageable pageable = PageRequest.of(pagina, tamano, Sort.by("titulo").ascending());
        return libroRepository.findAll(filtros, pageable).map(this::mapearEntidadAResponse);
    }

    @Transactional(readOnly = true)
    public LibroResponseDTO obtenerPorId(String id, boolean esAdmin) {
        Libro libro = buscarEntidadPorId(id);
        if (!esAdmin && Boolean.FALSE.equals(libro.getActivo())) {
            throw new RecursoNoEncontradoException("Libro no encontrado con id: " + id);
        }
        return mapearEntidadAResponse(libro);
    }

    public LibroResponseDTO actualizar(String id, LibroRequestDTO requestDTO) {
        Libro libro = buscarEntidadPorId(id);
        mapearRequestAEntidad(requestDTO, libro);
        Libro guardado = libroRepository.save(libro);
        return mapearEntidadAResponse(guardado);
    }

    public LibroResponseDTO activar(String id) {
        Libro libro = buscarEntidadPorId(id);
        libro.setActivo(true);
        return mapearEntidadAResponse(libroRepository.save(libro));
    }

    // Borrado lógico: el libro queda con activo = false en vez de borrarse.
    // Así no se rompen los pedidos antiguos que lo referencian en detalle_pedido.
    public void eliminar(String id) {
        Libro libro = buscarEntidadPorId(id);
        libro.setActivo(false);
        libroRepository.save(libro);
    }

    // Borrado físico explícito. Conserva el historial de pedidos al impedir borrar libros referenciados.
    public void eliminarPermanentemente(String id) {
        Libro libro = buscarEntidadPorId(id);
        if (detallePedidoRepository.existsByIdLibro(id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "No se puede eliminar físicamente el libro porque aparece en pedidos existentes"
            );
        }
        libroRepository.delete(libro);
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
        libro.setFormato(dto.getFormato());
        libro.setPaginas(dto.getPaginas());
        libro.setIdioma(dto.getIdioma());
        if (dto.getFechaPublicacion() != null) {
            libro.setFechaPublicacion(dto.getFechaPublicacion());
        } else if (dto.getAnio() != null) {
            libro.setFechaPublicacion(LocalDate.of(dto.getAnio(), 1, 1));
        }
        libro.setCategoria(dto.getCategoria());
        libro.setRegion(dto.getRegion());
        libro.setPrecio(dto.getPrecio());
        libro.setStock(dto.getStock());
        if (dto.getImagenUrl() != null && !dto.getImagenUrl().isBlank()) {
            libro.setImagenUrl(dto.getImagenUrl());
        }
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
        dto.setFormato(libro.getFormato());
        dto.setPaginas(libro.getPaginas());
        dto.setIdioma(libro.getIdioma());
        dto.setFechaPublicacion(libro.getFechaPublicacion());
        if (libro.getFechaPublicacion() != null) {
            dto.setAnio(libro.getFechaPublicacion().getYear());
        }
        dto.setCategoria(libro.getCategoria());
        dto.setRegion(libro.getRegion());
        dto.setPrecio(libro.getPrecio());
        dto.setStock(libro.getStock());
        dto.setImagenUrl(libro.getImagenUrl());
        dto.setActivo(libro.getActivo());
        return dto;
    }
}
