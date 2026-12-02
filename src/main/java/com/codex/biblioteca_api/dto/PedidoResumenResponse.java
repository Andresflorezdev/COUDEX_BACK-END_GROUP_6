package com.codex.biblioteca_api.dto;

import com.codex.biblioteca_api.model.EstadoPedido;
import com.codex.biblioteca_api.model.PedidoUsuario;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PedidoResumenResponse(
        Long idPedido,
        LocalDateTime fechaPedido,
        EstadoPedido estado,
        BigDecimal subtotal,
        BigDecimal costoEnvio,
        BigDecimal total
) {
    public static PedidoResumenResponse desde(PedidoUsuario p) {
        return new PedidoResumenResponse(
                p.getIdPedido(), p.getFechaPedido(), p.getEstado(),
                p.getSubtotal(), p.getCostoEnvio(), p.getTotal());
    }
}
