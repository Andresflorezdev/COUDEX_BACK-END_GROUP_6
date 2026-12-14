package com.codex.biblioteca_api.model;

/**
 * Estados de un pedido. Los valores deben existir en el tipo ENUM "estado_pedido" de PostgreSQL
 * (ver docs/migraciones/001_imagenes_estados_usuarios.sql).
 */
public enum EstadoPedido {
    pendiente,
    confirmado,
    preparando,
    en_camino,
    entregado,
    cancelado
}
