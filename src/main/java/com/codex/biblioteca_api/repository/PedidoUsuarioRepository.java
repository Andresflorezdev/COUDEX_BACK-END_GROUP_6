package com.codex.biblioteca_api.repository;

import com.codex.biblioteca_api.model.EstadoPedido;
import com.codex.biblioteca_api.model.PedidoUsuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PedidoUsuarioRepository extends JpaRepository<PedidoUsuario, Long> {

    List<PedidoUsuario> findByIdUsuario(Long idUsuario);
    List<PedidoUsuario> findByIdUsuarioAndEstado(Long idUsuario, EstadoPedido estado);
    List<PedidoUsuario> findByEstado(EstadoPedido estado);
}
