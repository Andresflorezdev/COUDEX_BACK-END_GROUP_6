package com.codex.biblioteca_api.repository;

import com.codex.biblioteca_api.model.EstadoPedido;
import com.codex.biblioteca_api.model.PedidoUsuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PedidoUsuarioRepository extends JpaRepository<PedidoUsuario, Long> {

    /** Devuelve filas [idUsuario, cantidadDePedidos] para todos los usuarios con pedidos. */
    @org.springframework.data.jpa.repository.Query(
            "select p.idUsuario, count(p) from PedidoUsuario p group by p.idUsuario")
    List<Object[]> contarPedidosPorUsuario();


    /** Filas [estado, cantidad] de todos los pedidos. */
    @org.springframework.data.jpa.repository.Query(
            "select p.estado, count(p) from PedidoUsuario p group by p.estado")
    List<Object[]> contarPorEstado();

    /** Suma de ventas (pedidos no cancelados) desde una fecha; devuelve 0 si no hay. */
    @org.springframework.data.jpa.repository.Query(
            "select coalesce(sum(p.total), 0) from PedidoUsuario p " +
            "where p.estado <> com.codex.biblioteca_api.model.EstadoPedido.cancelado and p.fechaPedido >= :desde")
    java.math.BigDecimal sumarVentasDesde(@org.springframework.data.repository.query.Param("desde") java.time.LocalDateTime desde);

    @org.springframework.data.jpa.repository.Query(
            "select count(p) from PedidoUsuario p where p.fechaPedido >= :desde")
    long contarDesde(@org.springframework.data.repository.query.Param("desde") java.time.LocalDateTime desde);

    List<PedidoUsuario> findByIdUsuario(Long idUsuario);
    List<PedidoUsuario> findByIdUsuarioAndEstado(Long idUsuario, EstadoPedido estado);
    List<PedidoUsuario> findByEstado(EstadoPedido estado);
}
