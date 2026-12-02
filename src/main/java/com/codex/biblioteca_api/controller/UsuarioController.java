package com.codex.biblioteca_api.controller;

import com.codex.biblioteca_api.dto.PedidoResumenResponse;
import com.codex.biblioteca_api.dto.UsuarioCreateRequest;
import com.codex.biblioteca_api.dto.UsuarioResponse;
import com.codex.biblioteca_api.dto.UsuarioUpdateRequest;
import com.codex.biblioteca_api.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResponse crear(@Valid @RequestBody UsuarioCreateRequest req) {
        return usuarioService.crear(req);
    }

    @GetMapping
    public List<UsuarioResponse> listar() {
        return usuarioService.listarActivos();
    }

    @GetMapping("/{id}")
    public UsuarioResponse obtener(@PathVariable Long id) {
        return usuarioService.obtener(id);
    }

    @PutMapping("/{id}")
    public UsuarioResponse actualizar(@PathVariable Long id,
                                      @Valid @RequestBody UsuarioUpdateRequest req) {
        return usuarioService.actualizar(id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void desactivar(@PathVariable Long id) {
        usuarioService.desactivar(id);
    }

    @GetMapping("/{id}/pedidos")
    public List<PedidoResumenResponse> pedidos(@PathVariable Long id) {
        return usuarioService.pedidosDe(id);
    }
}
