package com.codex.biblioteca_api.repositorio;

import com.codex.biblioteca_api.modelo.DetallePedido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DetallePedidoRepositorio extends JpaRepository<DetallePedido, Integer> {
}
