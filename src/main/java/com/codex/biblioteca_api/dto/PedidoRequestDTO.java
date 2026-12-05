package com.codex.biblioteca_api.dto;

import com.codex.biblioteca_api.model.EstadoPedido;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.Valid;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class PedidoRequestDTO {

    private Integer idDireccion;
    private LocalDateTime fechaPedido;
    private EstadoPedido estado;

    @DecimalMin(value = "0.0", message = "El subtotal no puede ser negativo")
    private BigDecimal subtotal;

    @DecimalMin(value = "0.0", message = "El costo de envío no puede ser negativo")
    private BigDecimal costoEnvio;

    private Long idUsuario;

    @Valid
    private List<PedidoProductoRequestDTO> productos;

    public PedidoRequestDTO() {}

    public Integer getIdDireccion() {
        return idDireccion;
    }

    public void setIdDireccion(Integer idDireccion) {
        this.idDireccion = idDireccion;
    }

    public LocalDateTime getFechaPedido() {
        return fechaPedido;
    }

    public void setFechaPedido(LocalDateTime fechaPedido) {
        this.fechaPedido = fechaPedido;
    }

    public EstadoPedido getEstado() {
        return estado;
    }

    public void setEstado(EstadoPedido estado) {
        this.estado = estado;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }

    public BigDecimal getCostoEnvio() {
        return costoEnvio;
    }

    public void setCostoEnvio(BigDecimal costoEnvio) {
        this.costoEnvio = costoEnvio;
    }

    public Long getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(Long idUsuario) {
        this.idUsuario = idUsuario;
    }

    public List<PedidoProductoRequestDTO> getProductos() {
        return productos;
    }

    public void setProductos(List<PedidoProductoRequestDTO> productos) {
        this.productos = productos;
    }
}
