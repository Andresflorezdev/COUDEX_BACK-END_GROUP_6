package com.codex.biblioteca_api.service;

import com.codex.biblioteca_api.dto.EstadisticasAdminResponse;
import com.codex.biblioteca_api.model.EstadoPedido;
import com.codex.biblioteca_api.model.RolUsuario;
import com.codex.biblioteca_api.repository.LibroRepository;
import com.codex.biblioteca_api.repository.PedidoUsuarioRepository;
import com.codex.biblioteca_api.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class EstadisticasAdminService {

    /** Un libro activo con este número de unidades o menos (y más de cero) se considera con stock bajo. */
    public static final int UMBRAL_STOCK_BAJO = 5;

    private final LibroRepository libroRepository;
    private final UsuarioRepository usuarioRepository;
    private final PedidoUsuarioRepository pedidoRepository;

    public EstadisticasAdminService(LibroRepository libroRepository,
                                    UsuarioRepository usuarioRepository,
                                    PedidoUsuarioRepository pedidoRepository) {
        this.libroRepository = libroRepository;
        this.usuarioRepository = usuarioRepository;
        this.pedidoRepository = pedidoRepository;
    }

    public EstadisticasAdminResponse obtener() {
        List<EstadisticasAdminResponse.StockCategoria> porCategoria = new ArrayList<>();
        for (Object[] fila : libroRepository.stockPorCategoria()) {
            porCategoria.add(new EstadisticasAdminResponse.StockCategoria(
                    String.valueOf(fila[0]), ((Number) fila[1]).longValue(), ((Number) fila[2]).longValue()));
        }
        var libros = new EstadisticasAdminResponse.Libros(
                libroRepository.countByActivo(true),
                libroRepository.countByActivo(false),
                libroRepository.sumarStockActivo(),
                libroRepository.countByActivoTrueAndStock(0),
                libroRepository.countByActivoTrueAndStockBetween(1, UMBRAL_STOCK_BAJO),
                UMBRAL_STOCK_BAJO,
                porCategoria);

        var usuarios = new EstadisticasAdminResponse.Usuarios(
                usuarioRepository.countByRolAndActivoTrue(RolUsuario.user),
                usuarioRepository.countByRolAndActivoTrue(RolUsuario.admin),
                usuarioRepository.countByActivo(false));

        // Todos los estados aparecen en la respuesta, aunque no tengan pedidos.
        Map<EstadoPedido, Long> conteo = new EnumMap<>(EstadoPedido.class);
        for (Object[] fila : pedidoRepository.contarPorEstado()) {
            conteo.put((EstadoPedido) fila[0], ((Number) fila[1]).longValue());
        }
        Map<String, Long> porEstado = new LinkedHashMap<>();
        long total = 0;
        for (EstadoPedido estado : EstadoPedido.values()) {
            long cantidad = conteo.getOrDefault(estado, 0L);
            porEstado.put(estado.name(), cantidad);
            total += cantidad;
        }
        LocalDateTime inicioDia = LocalDate.now().atStartOfDay();
        LocalDateTime inicioMes = LocalDate.now().withDayOfMonth(1).atStartOfDay();
        var pedidos = new EstadisticasAdminResponse.Pedidos(
                total,
                porEstado,
                pedidoRepository.contarDesde(inicioDia),
                pedidoRepository.sumarVentasDesde(inicioDia),
                pedidoRepository.sumarVentasDesde(inicioMes));

        return new EstadisticasAdminResponse(libros, usuarios, pedidos);
    }
}
