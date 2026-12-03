package com.codex.biblioteca_api.controller;

import com.codex.biblioteca_api.dto.PedidoRequestDTO;
import com.codex.biblioteca_api.dto.PedidoResponseDTO;
import com.codex.biblioteca_api.model.EstadoPedido;
import com.codex.biblioteca_api.service.PedidoUsuarioService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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
    public ResponseEntity<PedidoResponseDTO> crear(@RequestBody PedidoRequestDTO requestDTO) {
        PedidoResponseDTO creado = pedidoService.crear(requestDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    @GetMapping
    public ResponseEntity<List<PedidoResponseDTO>> listar( @RequestParam(required = false) Long idUsuario, @RequestParam(required = false) EstadoPedido estado) {
        return ResponseEntity.ok(pedidoService.listarTodos(idUsuario, estado));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PedidoResponseDTO> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(pedidoService.obtenerPorId(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PedidoResponseDTO> actualizar(@PathVariable Long id, @RequestBody PedidoRequestDTO requestDTO) {
        return ResponseEntity.ok(pedidoService.actualizar(id, requestDTO));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        pedidoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
