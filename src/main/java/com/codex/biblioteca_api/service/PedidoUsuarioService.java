package com.codex.biblioteca_api.service;

import com.codex.biblioteca_api.dto.PedidoRequestDTO;
import com.codex.biblioteca_api.dto.PedidoResponseDTO;
import com.codex.biblioteca_api.exception.RecursoNoEncontradoException;
import com.codex.biblioteca_api.model.EstadoPedido;
import com.codex.biblioteca_api.model.PedidoUsuario;
import com.codex.biblioteca_api.repository.PedidoUsuarioRepository;
import com.codex.biblioteca_api.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class PedidoUsuarioService {

    private final PedidoUsuarioRepository pedidoRepository;
    private final UsuarioRepository usuarioRepository;

    public PedidoUsuarioService(PedidoUsuarioRepository pedidoRepository,
                                UsuarioRepository usuarioRepository) {
        this.pedidoRepository = pedidoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public PedidoResponseDTO crear(PedidoRequestDTO requestDTO) {
        validarRequest(requestDTO);
        validarUsuarioExiste(requestDTO.getIdUsuario());

        PedidoUsuario pedido = new PedidoUsuario();
        mapearRequestAEntidad(requestDTO, pedido);

        if (pedido.getEstado() == null) {
            pedido.setEstado(EstadoPedido.pendiente);
        }
        if (pedido.getFechaPedido() == null) {
            pedido.setFechaPedido(LocalDateTime.now());
        }
        pedido.setTotal(calcularTotal(pedido.getSubtotal(), pedido.getCostoEnvio()));

        PedidoUsuario guardado = pedidoRepository.save(pedido);
        return mapearEntidadAResponse(guardado);
    }

    @Transactional(readOnly = true)
    public List<PedidoResponseDTO> listarTodos(Long idUsuario, EstadoPedido estado) {
        List<PedidoUsuario> pedidos;

        if (idUsuario != null) {
            if (!usuarioRepository.existsById(idUsuario)) {
                throw new RecursoNoEncontradoException("Usuario no encontrado con id: " + idUsuario);
            }
        }

        if (idUsuario != null && estado != null) {
            pedidos = pedidoRepository.findByIdUsuarioAndEstado(idUsuario, estado);
        } else if (idUsuario != null) {
            pedidos = pedidoRepository.findByIdUsuario(idUsuario);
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
    public PedidoResponseDTO obtenerPorId(Long id) {
        PedidoUsuario pedido = buscarEntidadPorId(id);
        return mapearEntidadAResponse(pedido);
    }

    public PedidoResponseDTO actualizar(Long id, PedidoRequestDTO requestDTO) {
        validarRequest(requestDTO);
        validarUsuarioExiste(requestDTO.getIdUsuario());
        PedidoUsuario pedido = buscarEntidadPorId(id);

        mapearRequestAEntidad(requestDTO, pedido);

        if (pedido.getFechaPedido() == null) {
            pedido.setFechaPedido(LocalDateTime.now());
        }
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

    private void validarRequest(PedidoRequestDTO requestDTO) {
        if (requestDTO == null) {
            throw new IllegalArgumentException("El cuerpo del pedido es obligatorio");
        }
        if (requestDTO.getIdUsuario() == null) {
            throw new IllegalArgumentException("El campo idUsuario es obligatorio");
        }
        if (requestDTO.getEstado() == null) {
            throw new IllegalArgumentException("El campo estado es obligatorio");
        }
        if (requestDTO.getSubtotal() == null || requestDTO.getSubtotal().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("El campo subtotal es obligatorio y debe ser mayor o igual a 0");
        }
        if (requestDTO.getCostoEnvio() != null && requestDTO.getCostoEnvio().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("El campo costoEnvio no puede ser negativo");
        }
    }

    private void validarUsuarioExiste(Long idUsuario) {
        if (!usuarioRepository.existsById(idUsuario)) {
            throw new RecursoNoEncontradoException("Usuario no encontrado con id: " + idUsuario);
        }
    }

    private BigDecimal calcularTotal(BigDecimal subtotal, BigDecimal costoEnvio) {
        BigDecimal envio = BigDecimal.ZERO;
        if (costoEnvio != null) {
            envio = costoEnvio;
        }
        return subtotal.add(envio);
    }

    private void mapearRequestAEntidad(PedidoRequestDTO requestDTO, PedidoUsuario destino) {
        destino.setIdDireccion((requestDTO.getIdDireccion()));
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
