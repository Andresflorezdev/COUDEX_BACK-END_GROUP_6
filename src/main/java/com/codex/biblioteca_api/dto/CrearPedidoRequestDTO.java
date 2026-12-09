package com.codex.biblioteca_api.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public class CrearPedidoRequestDTO {

    @NotEmpty(message = "El pedido debe incluir al menos un producto")
    @Valid
    private List<PedidoProductoRequestDTO> productos;

    public List<PedidoProductoRequestDTO> getProductos() {
        return productos;
    }

    public void setProductos(List<PedidoProductoRequestDTO> productos) {
        this.productos = productos;
    }
}
