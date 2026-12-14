package com.codex.biblioteca_api.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/** Cifras reales para el panel de administración, calculadas directamente sobre la base de datos. */
public record EstadisticasAdminResponse(
        Libros libros,
        Usuarios usuarios,
        Pedidos pedidos
) {
    public record Libros(
            long activos,
            long inactivos,
            long unidadesEnStock,
            long agotados,
            long stockBajo,
            int umbralStockBajo,
            List<StockCategoria> stockPorCategoria
    ) {}

    public record StockCategoria(String categoria, long unidades, long titulos) {}

    public record Usuarios(long clientesActivos, long administradoresActivos, long inactivos) {}

    public record Pedidos(
            long total,
            Map<String, Long> porEstado,
            long pedidosHoy,
            BigDecimal ventasHoy,
            BigDecimal ventasMes
    ) {}
}
