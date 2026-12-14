package com.codex.biblioteca_api.dto;

import com.codex.biblioteca_api.model.EstadoPedido;
import jakarta.validation.constraints.NotNull;

public record CambiarEstadoPedidoRequestDTO(
        @NotNull(message = "El estado es obligatorio") EstadoPedido estado
) {
}
