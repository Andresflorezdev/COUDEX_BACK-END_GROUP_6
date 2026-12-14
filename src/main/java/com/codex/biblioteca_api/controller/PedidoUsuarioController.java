package com.codex.biblioteca_api.controller;

import com.codex.biblioteca_api.config.auth.JwtUtils;
import com.codex.biblioteca_api.dto.CambiarEstadoPedidoRequestDTO;
import com.codex.biblioteca_api.dto.PedidoRequestDTO;
import com.codex.biblioteca_api.dto.CrearPedidoRequestDTO;
import com.codex.biblioteca_api.dto.PedidoResponseDTO;
import com.codex.biblioteca_api.dto.DetallePedidoResponseDTO;
import com.codex.biblioteca_api.model.EstadoPedido;
import com.codex.biblioteca_api.service.PedidoUsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pedidos")
@Tag(name = "Pedidos")
public class PedidoUsuarioController {

    private final PedidoUsuarioService pedidoService;

    public PedidoUsuarioController(PedidoUsuarioService pedidoService) {
        this.pedidoService = pedidoService;
    }

    @PostMapping
    @Operation(summary = "Crea un pedido para el usuario autenticado")
    public ResponseEntity<PedidoResponseDTO> crear(@Valid @RequestBody CrearPedidoRequestDTO requestDTO,
                                                   @AuthenticationPrincipal Jwt jwt) {
        PedidoResponseDTO creado = pedidoService.crear(requestDTO, JwtUtils.obtenerIdUsuario(jwt));
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    @GetMapping
    @Operation(summary = "Lista pedidos (requiere sesión; user ve los propios, admin ve todos y puede filtrar)")
    public ResponseEntity<List<PedidoResponseDTO>> listar(@RequestParam(required = false) Long idUsuario,
                                                          @RequestParam(required = false) EstadoPedido estado,
                                                          @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(pedidoService.listarTodos(
                idUsuario, estado, JwtUtils.obtenerIdUsuario(jwt), JwtUtils.esAdmin(jwt)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtiene un pedido (requiere sesión; propio o cualquiera si es admin)")
    public ResponseEntity<PedidoResponseDTO> obtenerPorId(@PathVariable Long id,
                                                          @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(pedidoService.obtenerPorId(
                id, JwtUtils.obtenerIdUsuario(jwt), JwtUtils.esAdmin(jwt)));
    }

    @GetMapping("/{id}/detalles")
    @Operation(summary = "Lista los detalles del pedido (requiere sesión; pedido propio o admin)")
    public ResponseEntity<List<DetallePedidoResponseDTO>> listarDetalles(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(pedidoService.listarDetalles(
                id, JwtUtils.obtenerIdUsuario(jwt), JwtUtils.esAdmin(jwt)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('admin')")
    @Operation(summary = "Actualiza un pedido (requiere rol admin)")
    public ResponseEntity<PedidoResponseDTO> actualizar(@PathVariable Long id,
                                                        @Valid @RequestBody PedidoRequestDTO requestDTO) {
        return ResponseEntity.ok(pedidoService.actualizar(id, requestDTO));
    }

    @PatchMapping("/{id}/estado")
    @PreAuthorize("hasRole('admin')")
    @Operation(summary = "Cambia el estado de un pedido validando el flujo; al cancelar devuelve el stock (requiere rol admin)")
    public ResponseEntity<PedidoResponseDTO> cambiarEstado(@PathVariable Long id,
                                                           @Valid @RequestBody CambiarEstadoPedidoRequestDTO requestDTO) {
        return ResponseEntity.ok(pedidoService.cambiarEstado(id, requestDTO.estado()));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('admin')")
    @Operation(summary = "Elimina un pedido (requiere rol admin)")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        pedidoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
