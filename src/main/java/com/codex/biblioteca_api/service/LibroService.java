package com.codex.biblioteca_api.service;

import com.codex.biblioteca_api.dto.ActualizarLibroMultipartRequestDTO;
import com.codex.biblioteca_api.dto.CrearLibroMultipartRequestDTO;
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
import com.codex.biblioteca_api.service.storage.SupabaseImageStorageService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;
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
    private final SupabaseImageStorageService imageStorageService;

    public LibroService(LibroRepository libroRepository,
                        DetallePedidoRepository detallePedidoRepository,
                        SupabaseImageStorageService imageStorageService) {
        this.libroRepository = libroRepository;
        this.detallePedidoRepository = detallePedidoRepository;
        this.imageStorageService = imageStorageService;
    }

    /**
     * Crea un libro subiendo hasta tres imágenes (frontal obligatoria, lateral y abierta opcionales).
     * Si algo falla después de subir archivos, los ya subidos se eliminan para no dejar huérfanos.
     */
    public LibroResponseDTO crearConImagenes(CrearLibroMultipartRequestDTO formulario) {
        List<String> subidas = new ArrayList<>();
        try {
            formulario.setImagenUrl(subirImagen(formulario.getImagen(), subidas));
            formulario.setImagenLateralUrl(subirImagen(formulario.getImagenLateral(), subidas));
            formulario.setImagenAbiertaUrl(subirImagen(formulario.getImagenAbierta(), subidas));
            return crear(formulario);
        } catch (RuntimeException ex) {
            subidas.forEach(imageStorageService::eliminarSilencioso);
            throw ex;
        }
    }

    /**
     * Actualiza un libro. Cada imagen enviada reemplaza solo a su propia posición; las que no se
     * envían se conservan. Las imágenes reemplazadas se borran del almacenamiento una vez confirmada
     * la transacción.
     */
    public LibroResponseDTO actualizarConImagenes(String id, ActualizarLibroMultipartRequestDTO formulario) {
        Libro actual = buscarEntidadPorId(id);
        String frontalAnterior = actual.getImagenUrl();
        String lateralAnterior = actual.getImagenLateralUrl();
        String abiertaAnterior = actual.getImagenAbiertaUrl();

        List<String> subidas = new ArrayList<>();
        try {
            // Las URL nunca se aceptan como texto del formulario: solo las que genera la subida.
            formulario.setImagenUrl(subirImagen(formulario.getImagen(), subidas));
            formulario.setImagenLateralUrl(subirImagen(formulario.getImagenLateral(), subidas));
            formulario.setImagenAbiertaUrl(subirImagen(formulario.getImagenAbierta(), subidas));
            LibroResponseDTO respuesta = actualizar(id, formulario);

            List<String> reemplazadas = new ArrayList<>();
            if (formulario.getImagenUrl() != null) reemplazadas.add(frontalAnterior);
            if (formulario.getImagenLateralUrl() != null) reemplazadas.add(lateralAnterior);
            if (formulario.getImagenAbiertaUrl() != null) reemplazadas.add(abiertaAnterior);
            eliminarImagenesTrasCommit(reemplazadas);
            return respuesta;
        } catch (RuntimeException ex) {
            subidas.forEach(imageStorageService::eliminarSilencioso);
            throw ex;
        }
    }

    private String subirImagen(MultipartFile archivo, List<String> subidas) {
        if (archivo == null || archivo.isEmpty()) {
            return null;
        }
        String url = imageStorageService.subir(archivo).url();
        subidas.add(url);
        return url;
    }

    /** Borra archivos del almacenamiento solo si la transacción de base de datos se confirma. */
    private void eliminarImagenesTrasCommit(List<String> urls) {
        List<String> pendientes = urls.stream().filter(u -> u != null && !u.isBlank()).toList();
        if (pendientes.isEmpty()) {
            return;
        }
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    pendientes.forEach(imageStorageService::eliminarSilencioso);
                }
            });
        } else {
            pendientes.forEach(imageStorageService::eliminarSilencioso);
        }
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
        List<String> imagenes = List.of(
                libro.getImagenUrl() == null ? "" : libro.getImagenUrl(),
                libro.getImagenLateralUrl() == null ? "" : libro.getImagenLateralUrl(),
                libro.getImagenAbiertaUrl() == null ? "" : libro.getImagenAbiertaUrl());
        libroRepository.delete(libro);
        eliminarImagenesTrasCommit(imagenes);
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
        libro.setFechaPublicacion(LocalDate.of(dto.getAnio(), 1, 1));
        libro.setCategoria(dto.getCategoria());
        libro.setRegion(dto.getRegion());
        libro.setPrecio(dto.getPrecio());
        libro.setStock(dto.getStock());
        if (dto.getImagenUrl() != null && !dto.getImagenUrl().isBlank()) {
            libro.setImagenUrl(dto.getImagenUrl());
        }
        if (dto.getImagenLateralUrl() != null && !dto.getImagenLateralUrl().isBlank()) {
            libro.setImagenLateralUrl(dto.getImagenLateralUrl());
        }
        if (dto.getImagenAbiertaUrl() != null && !dto.getImagenAbiertaUrl().isBlank()) {
            libro.setImagenAbiertaUrl(dto.getImagenAbiertaUrl());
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
        dto.setImagenLateralUrl(libro.getImagenLateralUrl());
        dto.setImagenAbiertaUrl(libro.getImagenAbiertaUrl());
        dto.setActivo(libro.getActivo());
        return dto;
    }
}
