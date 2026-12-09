package com.codex.biblioteca_api.dto;

import com.codex.biblioteca_api.model.DetallePedido;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;

public record DetallePedidoResponseDTO(
        @JsonProperty("id_detalle") Integer idDetalle,
        @JsonProperty("id_pedido") Long idPedido,
        @JsonProperty("id_libro") String idLibro,
        Integer cantidad,
        @JsonProperty("precio_unitario") BigDecimal precioUnitario
) {
    public static DetallePedidoResponseDTO desde(DetallePedido detalle) {
        return new DetallePedidoResponseDTO(
                detalle.getIdDetalle(),
                detalle.getIdPedido(),
                detalle.getIdLibro(),
                detalle.getCantidad(),
                detalle.getPrecioUnitario());
    }
}
