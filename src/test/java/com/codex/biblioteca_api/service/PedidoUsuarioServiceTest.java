package com.codex.biblioteca_api.service;

import com.codex.biblioteca_api.dto.CrearPedidoRequestDTO;
import com.codex.biblioteca_api.dto.PedidoProductoRequestDTO;
import com.codex.biblioteca_api.model.DetallePedido;
import com.codex.biblioteca_api.model.EstadoPedido;
import com.codex.biblioteca_api.model.Libro;
import com.codex.biblioteca_api.model.PedidoUsuario;
import com.codex.biblioteca_api.repository.DetallePedidoRepository;
import com.codex.biblioteca_api.repository.LibroRepository;
import com.codex.biblioteca_api.repository.PedidoUsuarioRepository;
import com.codex.biblioteca_api.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PedidoUsuarioServiceTest {

    @Mock PedidoUsuarioRepository pedidoRepository;
    @Mock DetallePedidoRepository detallePedidoRepository;
    @Mock UsuarioRepository usuarioRepository;
    @Mock LibroRepository libroRepository;

    PedidoUsuarioService service;
    Libro libro;

    @BeforeEach
    void preparar() {
        service = new PedidoUsuarioService(pedidoRepository, detallePedidoRepository, usuarioRepository, libroRepository);
        libro = new Libro();
        libro.setIdLibro("LIB0000001");
        libro.setTitulo("Cien años de soledad");
        libro.setPrecio(new BigDecimal("50000"));
        libro.setStock(3);
        libro.setActivo(true);
        lenient().when(libroRepository.buscarPorIdConBloqueo("LIB0000001")).thenReturn(Optional.of(libro));
        lenient().when(usuarioRepository.existsById(7L)).thenReturn(true);
        lenient().when(usuarioRepository.findAllById(any())).thenReturn(List.of());
        lenient().when(libroRepository.findAllById(any())).thenReturn(List.of(libro));
    }

    private CrearPedidoRequestDTO pedidoDe(int cantidad) {
        PedidoProductoRequestDTO item = new PedidoProductoRequestDTO();
        item.setIdLibro("LIB0000001");
        item.setCantidad(cantidad);
        CrearPedidoRequestDTO req = new CrearPedidoRequestDTO();
        req.setProductos(List.of(item));
        return req;
    }

    private PedidoUsuario pedidoEnEstado(EstadoPedido estado) {
        PedidoUsuario p = new PedidoUsuario();
        p.setIdPedido(10L);
        p.setIdUsuario(7L);
        p.setEstado(estado);
        p.setSubtotal(BigDecimal.TEN);
        p.setTotal(BigDecimal.TEN);
        when(pedidoRepository.findById(10L)).thenReturn(Optional.of(p));
        lenient().when(pedidoRepository.save(any(PedidoUsuario.class))).thenAnswer(i -> i.getArgument(0));
        return p;
    }

    private void conDetalle(int cantidad) {
        DetallePedido d = new DetallePedido();
        d.setIdPedido(10L);
        d.setIdLibro("LIB0000001");
        d.setCantidad(cantidad);
        d.setPrecioUnitario(new BigDecimal("50000"));
        lenient().when(detallePedidoRepository.findByIdPedidoOrderByIdDetalleAsc(10L)).thenReturn(List.of(d));
        lenient().when(detallePedidoRepository.findByIdPedidoIn(any())).thenReturn(List.of(d));
    }

    @Test
    void crearDescuentaStockDelLibro() {
        when(pedidoRepository.save(any(PedidoUsuario.class))).thenAnswer(i -> {
            PedidoUsuario p = i.getArgument(0);
            p.setIdPedido(10L);
            return p;
        });
        service.crear(pedidoDe(2), 7L);
        assertEquals(1, libro.getStock());
    }

    @Test
    void crearRechazaCantidadMayorAlStock() {
        assertThrows(IllegalArgumentException.class, () -> service.crear(pedidoDe(4), 7L));
        assertEquals(3, libro.getStock());
        verify(pedidoRepository, never()).save(any());
    }

    @Test
    void crearRechazaLibroInactivo() {
        libro.setActivo(false);
        assertThrows(IllegalArgumentException.class, () -> service.crear(pedidoDe(1), 7L));
    }

    @Test
    void cancelarUnPedidoDevuelveElStock() {
        pedidoEnEstado(EstadoPedido.pendiente);
        conDetalle(2);
        service.cambiarEstado(10L, EstadoPedido.cancelado);
        assertEquals(5, libro.getStock());
    }

    @Test
    void noSePuedeSaltarDePendienteAEntregado() {
        pedidoEnEstado(EstadoPedido.pendiente);
        assertThrows(IllegalArgumentException.class, () -> service.cambiarEstado(10L, EstadoPedido.entregado));
    }

    @Test
    void unPedidoEntregadoYaNoCambia() {
        pedidoEnEstado(EstadoPedido.entregado);
        assertThrows(IllegalArgumentException.class, () -> service.cambiarEstado(10L, EstadoPedido.cancelado));
        assertEquals(3, libro.getStock());
    }

    @Test
    void cancelarDosVecesNoDevuelveStockDosVeces() {
        pedidoEnEstado(EstadoPedido.cancelado);
        conDetalle(2);
        service.cambiarEstado(10L, EstadoPedido.cancelado);
        assertEquals(3, libro.getStock());
    }

    @Test
    void flujoCompletoHastaEntregado() {
        PedidoUsuario p = pedidoEnEstado(EstadoPedido.pendiente);
        conDetalle(1);
        service.cambiarEstado(10L, EstadoPedido.confirmado);
        service.cambiarEstado(10L, EstadoPedido.preparando);
        service.cambiarEstado(10L, EstadoPedido.en_camino);
        service.cambiarEstado(10L, EstadoPedido.entregado);
        assertEquals(EstadoPedido.entregado, p.getEstado());
        assertEquals(3, libro.getStock());
    }
}
