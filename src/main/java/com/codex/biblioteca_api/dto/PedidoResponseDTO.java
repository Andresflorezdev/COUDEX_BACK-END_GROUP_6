package com.codex.biblioteca_api.dto;

import com.codex.biblioteca_api.model.EstadoPedido;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class PedidoResponseDTO {

    private Long idPedido;
    private Integer idDireccion;
    private LocalDateTime fechaPedido;
    private EstadoPedido estado;
    private BigDecimal subtotal;
    private BigDecimal costoEnvio;
    private BigDecimal total;
    private Long idUsuario;
    // Datos del cliente y de los libros para que las pantallas no tengan que consultarlos uno a uno.
    private String cliente;
    private String correoCliente;
    private String ciudadCliente;
    private List<ItemPedidoResponseDTO> detalles = new ArrayList<>();

    public PedidoResponseDTO() {}

    public PedidoResponseDTO(Long idPedido, Integer idDireccion, LocalDateTime fechaPedido, EstadoPedido estado, BigDecimal subtotal, BigDecimal costoEnvio, BigDecimal total, Long idUsuario) {
        this.idPedido = idPedido;
        this.idDireccion = idDireccion;
        this.fechaPedido = fechaPedido;
        this.estado = estado;
        this.subtotal = subtotal;
        this.costoEnvio = costoEnvio;
        this.total = total;
        this.idUsuario = idUsuario;
    }

    public Long getIdPedido() {
        return idPedido;
    }

    public void setIdPedido(Long idPedido) {
        this.idPedido = idPedido;
    }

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

    public BigDecimal getTotal() {
        return total;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }

    public Long getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(Long idUsuario) {
        this.idUsuario = idUsuario;
    }

    public String getCliente() {
        return cliente;
    }

    public void setCliente(String cliente) {
        this.cliente = cliente;
    }

    public String getCorreoCliente() {
        return correoCliente;
    }

    public void setCorreoCliente(String correoCliente) {
        this.correoCliente = correoCliente;
    }

    public String getCiudadCliente() {
        return ciudadCliente;
    }

    public void setCiudadCliente(String ciudadCliente) {
        this.ciudadCliente = ciudadCliente;
    }

    public List<ItemPedidoResponseDTO> getDetalles() {
        return detalles;
    }

    public void setDetalles(List<ItemPedidoResponseDTO> detalles) {
        this.detalles = detalles;
    }
}
