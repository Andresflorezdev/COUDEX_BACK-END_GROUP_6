package com.codex.biblioteca_api.repository;

import com.codex.biblioteca_api.model.DetallePedido;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DetallePedidoRepository extends JpaRepository<DetallePedido, Integer> {

    List<DetallePedido> findByIdPedidoOrderByIdDetalleAsc(Long idPedido);

    List<DetallePedido> findByIdPedidoIn(java.util.Collection<Long> idsPedido);

    boolean existsByIdLibro(String idLibro);

    void deleteByIdPedido(Long idPedido);
}
