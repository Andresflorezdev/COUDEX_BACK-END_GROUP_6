package com.codex.biblioteca_api.dto;

import java.math.BigDecimal;

/** Línea de un pedido con los datos del libro que las pantallas necesitan mostrar. */
public record ItemPedidoResponseDTO(
        String idLibro,
        String titulo,
        String autor,
        String imagenUrl,
        Integer cantidad,
        BigDecimal precioUnitario
) {
}
