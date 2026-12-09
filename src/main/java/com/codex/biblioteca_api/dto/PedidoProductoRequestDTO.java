package com.codex.biblioteca_api.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import com.fasterxml.jackson.annotation.JsonProperty;

public class PedidoProductoRequestDTO {

    @NotBlank(message = "El id del libro es obligatorio")
    @Size(max = 10, message = "El id del libro no puede superar 10 caracteres")
    @JsonProperty("id_libro")
    private String idLibro;

    @NotNull(message = "La cantidad es obligatoria")
    @Min(value = 1, message = "La cantidad debe ser mayor que cero")
    private Integer cantidad;

    @JsonProperty("id_libro")
    public String getIdLibro() {
        return idLibro;
    }

    @JsonProperty("id_libro")
    public void setIdLibro(String idLibro) {
        this.idLibro = idLibro;
    }

    public Integer getCantidad() {
        return cantidad;
    }

    public void setCantidad(Integer cantidad) {
        this.cantidad = cantidad;
    }
}
