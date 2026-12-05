package com.codex.biblioteca_api.service;

import com.codex.biblioteca_api.dto.PedidoRequestDTO;
import com.codex.biblioteca_api.dto.PedidoProductoRequestDTO;
import com.codex.biblioteca_api.dto.PedidoResponseDTO;
import com.codex.biblioteca_api.exception.RecursoNoEncontradoException;
import com.codex.biblioteca_api.model.EstadoPedido;
import com.codex.biblioteca_api.model.PedidoUsuario;
import com.codex.biblioteca_api.model.Libro;
import com.codex.biblioteca_api.repository.LibroRepository;
import com.codex.biblioteca_api.repository.PedidoUsuarioRepository;
import com.codex.biblioteca_api.repository.UsuarioRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.HashMap;
import java.util.Map;

@Service
@Transactional
public class PedidoUsuarioService {

    private final PedidoUsuarioRepository pedidoRepository;
    private final UsuarioRepository usuarioRepository;
    private final LibroRepository libroRepository;

    public PedidoUsuarioService(PedidoUsuarioRepository pedidoRepository,
                                UsuarioRepository usuarioRepository,
                                LibroRepository libroRepository) {
        this.pedidoRepository = pedidoRepository;
        this.usuarioRepository = usuarioRepository;
        this.libroRepository = libroRepository;
    }

    public PedidoResponseDTO crear(PedidoRequestDTO requestDTO, Long callerId, boolean esAdmin) {
        if (requestDTO == null || requestDTO.getProductos() == null || requestDTO.getProductos().isEmpty()) {
            throw new IllegalArgumentException("El pedido debe incluir al menos un producto");
        }
        BigDecimal subtotal = calcularSubtotalYValidarProductos(requestDTO.getProductos());

        Long idUsuarioObjetivo;
        if (esAdmin) {
            idUsuarioObjetivo = requestDTO.getIdUsuario();
        } else {
            idUsuarioObjetivo = callerId;
        }
        if (idUsuarioObjetivo == null) {
            throw new IllegalArgumentException("El campo idUsuario es obligatorio");
        }
        validarUsuarioExiste(idUsuarioObjetivo);

        PedidoUsuario pedido = new PedidoUsuario();
        pedido.setIdDireccion(requestDTO.getIdDireccion());
        pedido.setIdUsuario(idUsuarioObjetivo);
        pedido.setEstado(EstadoPedido.pendiente);
        pedido.setFechaPedido(LocalDateTime.now());
        pedido.setSubtotal(subtotal);
        // El envío no tiene una regla de negocio configurada todavía.
        pedido.setCostoEnvio(BigDecimal.ZERO);
        pedido.setTotal(pedido.getSubtotal());

        PedidoUsuario guardado = pedidoRepository.save(pedido);
        return mapearEntidadAResponse(guardado);
    }

    @Transactional(readOnly = true)
    public List<PedidoResponseDTO> listarTodos(Long idUsuario, EstadoPedido estado, Long callerId, boolean esAdmin) {
        Long filtroUsuario = idUsuario;
        if (!esAdmin) {
            if (idUsuario != null && !idUsuario.equals(callerId)) {
                throw new AccessDeniedException("No tienes permisos para consultar pedidos de otro usuario");
            }
            filtroUsuario = callerId;
        }

        if (filtroUsuario != null) {
            validarUsuarioExiste(filtroUsuario);
        }

        List<PedidoUsuario> pedidos;
        if (filtroUsuario != null && estado != null) {
            pedidos = pedidoRepository.findByIdUsuarioAndEstado(filtroUsuario, estado);
        } else if (filtroUsuario != null) {
            pedidos = pedidoRepository.findByIdUsuario(filtroUsuario);
        } else if (estado != null) {
            pedidos = pedidoRepository.findByEstado(estado);
        } else {
            pedidos = pedidoRepository.findAll();
        }

        List<PedidoResponseDTO> respuesta = new ArrayList<>();
        for (PedidoUsuario pedido : pedidos) {
            respuesta.add(mapearEntidadAResponse(pedido));
        }
        return respuesta;
    }

    @Transactional(readOnly = true)
    public PedidoResponseDTO obtenerPorId(Long id, Long callerId, boolean esAdmin) {
        PedidoUsuario pedido = buscarEntidadPorId(id);
        if (!esAdmin && !pedido.getIdUsuario().equals(callerId)) {
            throw new AccessDeniedException("No tienes permisos para consultar este pedido");
        }
        return mapearEntidadAResponse(pedido);
    }

    public PedidoResponseDTO actualizar(Long id, PedidoRequestDTO requestDTO) {
        validarMontosActualizacion(requestDTO);
        PedidoUsuario pedido = buscarEntidadPorId(id);

        Long idUsuarioObjetivo;
        if (requestDTO.getIdUsuario() != null) {
            idUsuarioObjetivo = requestDTO.getIdUsuario();
        } else {
            idUsuarioObjetivo = pedido.getIdUsuario();
        }
        validarUsuarioExiste(idUsuarioObjetivo);

        EstadoPedido estadoFinal;
        if (requestDTO.getEstado() != null) {
            estadoFinal = requestDTO.getEstado();
        } else {
            estadoFinal = pedido.getEstado();
        }
        LocalDateTime fechaFinal;
        if (requestDTO.getFechaPedido() != null) {
            fechaFinal = requestDTO.getFechaPedido();
        } else if (pedido.getFechaPedido() != null) {
            fechaFinal = pedido.getFechaPedido();
        } else {
            fechaFinal = LocalDateTime.now();
        }

        mapearRequestAEntidad(requestDTO, pedido);
        pedido.setIdUsuario(idUsuarioObjetivo);
        pedido.setEstado(estadoFinal);
        pedido.setFechaPedido(fechaFinal);
        pedido.setTotal(calcularTotal(pedido.getSubtotal(), pedido.getCostoEnvio()));

        PedidoUsuario actualizado = pedidoRepository.save(pedido);
        return mapearEntidadAResponse(actualizado);
    }

    public void eliminar(Long id) {
        PedidoUsuario pedido = buscarEntidadPorId(id);
        pedidoRepository.delete(pedido);
    }

    private PedidoUsuario buscarEntidadPorId(Long id) {
        Optional<PedidoUsuario> pedidoOptional = pedidoRepository.findById(id);
        if (pedidoOptional.isEmpty()) {
            throw new RecursoNoEncontradoException("Pedido no encontrado con id: " + id);
        }
        return pedidoOptional.get();
    }

    private void validarMontosActualizacion(PedidoRequestDTO requestDTO) {
        if (requestDTO == null) {
            throw new IllegalArgumentException("El cuerpo del pedido es obligatorio");
        }
        if (requestDTO.getSubtotal() == null || requestDTO.getSubtotal().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("El campo subtotal es obligatorio y debe ser mayor o igual a 0");
        }
        if (requestDTO.getCostoEnvio() != null && requestDTO.getCostoEnvio().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("El campo costoEnvio no puede ser negativo");
        }
    }

    private BigDecimal calcularSubtotalYValidarProductos(List<PedidoProductoRequestDTO> productos) {
        Map<String, Long> cantidadesPorLibro = new HashMap<>();
        for (PedidoProductoRequestDTO producto : productos) {
            if (producto == null || producto.getIdLibro() == null || producto.getIdLibro().isBlank()) {
                throw new IllegalArgumentException("Cada producto debe tener un id de libro");
            }
            if (producto.getCantidad() == null || producto.getCantidad() < 1) {
                throw new IllegalArgumentException("La cantidad de cada producto debe ser mayor que cero");
            }
            cantidadesPorLibro.merge(producto.getIdLibro(), producto.getCantidad().longValue(), Long::sum);
        }

        BigDecimal subtotal = BigDecimal.ZERO;
        for (Map.Entry<String, Long> entrada : cantidadesPorLibro.entrySet()) {
            Libro libro = libroRepository.findById(entrada.getKey())
                    .orElseThrow(() -> new RecursoNoEncontradoException(
                            "Libro no encontrado con id: " + entrada.getKey()));
            if (!Boolean.TRUE.equals(libro.getActivo())) {
                throw new IllegalArgumentException("El libro " + entrada.getKey() + " no está disponible");
            }
            if (libro.getStock() < entrada.getValue()) {
                throw new IllegalArgumentException("Stock insuficiente para el libro " + entrada.getKey());
            }
            subtotal = subtotal.add(libro.getPrecio().multiply(BigDecimal.valueOf(entrada.getValue())));
        }
        return subtotal;
    }

    private void validarUsuarioExiste(Long idUsuario) {
        if (!usuarioRepository.existsById(idUsuario)) {
            throw new RecursoNoEncontradoException("Usuario no encontrado con id: " + idUsuario);
        }
    }

    private BigDecimal calcularTotal(BigDecimal subtotal, BigDecimal costoEnvio) {
        BigDecimal envio;
        if (costoEnvio != null) {
            envio = costoEnvio;
        } else {
            envio = BigDecimal.ZERO;
        }
        return subtotal.add(envio);
    }

    private void mapearRequestAEntidad(PedidoRequestDTO requestDTO, PedidoUsuario destino) {
        destino.setIdDireccion(requestDTO.getIdDireccion());
        destino.setFechaPedido(requestDTO.getFechaPedido());
        destino.setEstado(requestDTO.getEstado());
        destino.setSubtotal(requestDTO.getSubtotal());
        destino.setCostoEnvio(requestDTO.getCostoEnvio());
        destino.setIdUsuario(requestDTO.getIdUsuario());
    }

    private PedidoResponseDTO mapearEntidadAResponse(PedidoUsuario entidad) {
        return new PedidoResponseDTO(
                entidad.getIdPedido(),
                entidad.getIdDireccion(),
                entidad.getFechaPedido(),
                entidad.getEstado(),
                entidad.getSubtotal(),
                entidad.getCostoEnvio(),
                entidad.getTotal(),
                entidad.getIdUsuario()
        );
    }
}
