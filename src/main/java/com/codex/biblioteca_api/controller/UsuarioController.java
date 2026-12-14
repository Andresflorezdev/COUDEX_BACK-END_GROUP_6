package com.codex.biblioteca_api.controller;

import com.codex.biblioteca_api.config.auth.JwtUtils;
import com.codex.biblioteca_api.dto.AdminCrearUsuarioRequest;
import com.codex.biblioteca_api.dto.CambiarPasswordRequest;
import com.codex.biblioteca_api.dto.UsuarioCreadoResponse;
import com.codex.biblioteca_api.dto.UsuarioResponse;
import com.codex.biblioteca_api.dto.UsuarioUpdateRequest;
import com.codex.biblioteca_api.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
@Tag(name = "Usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping
    @PreAuthorize("hasRole('admin')")
    @Operation(summary = "Lista usuarios (requiere rol admin)")
    public List<UsuarioResponse> listar(@RequestParam(required = false) Boolean activo) {
        return usuarioService.listar(activo);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('admin')")
    @Operation(summary = "Crea una cuenta de cliente o administrador (solo admin). Sin contraseña, genera una temporal")
    public UsuarioCreadoResponse crear(@Valid @RequestBody AdminCrearUsuarioRequest req) {
        return usuarioService.crearComoAdmin(req);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtiene un usuario por id (requiere sesión; cuenta propia o cualquier usuario si es admin)")
    public UsuarioResponse obtener(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        return usuarioService.obtener(id, JwtUtils.obtenerIdUsuario(jwt), JwtUtils.esAdmin(jwt));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualiza datos de usuario (requiere sesión; cuenta propia o cualquier usuario si es admin)")
    public UsuarioResponse actualizar(@PathVariable Long id,
                                      @Valid @RequestBody UsuarioUpdateRequest req,
                                      @AuthenticationPrincipal Jwt jwt) {
        return usuarioService.actualizar(id, req, JwtUtils.obtenerIdUsuario(jwt), JwtUtils.esAdmin(jwt));
    }

    @PatchMapping("/{id}/password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Cambia la contraseña (requiere sesión; cuenta propia o cualquier usuario si es admin)")
    public void cambiarPassword(@PathVariable Long id,
                                @Valid @RequestBody CambiarPasswordRequest req,
                                @AuthenticationPrincipal Jwt jwt) {
        usuarioService.cambiarPassword(id, req, JwtUtils.obtenerIdUsuario(jwt), JwtUtils.esAdmin(jwt));
    }

    @PatchMapping("/{id}/activar")
    @PreAuthorize("hasRole('admin')")
    @Operation(summary = "Activa la cuenta de un usuario (solo admin)")
    public UsuarioResponse activar(@PathVariable Long id) {
        return usuarioService.activar(id);
    }

    @PatchMapping("/{id}/desactivar")
    @PreAuthorize("hasRole('admin')")
    @Operation(summary = "Desactiva la cuenta de otro usuario (solo admin; no su propia cuenta)")
    public UsuarioResponse desactivarComoAdmin(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        return usuarioService.desactivarComoAdmin(id, JwtUtils.obtenerIdUsuario(jwt));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Desactiva la cuenta propia (requiere sesión)")
    public void desactivar(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        usuarioService.desactivar(id, JwtUtils.obtenerIdUsuario(jwt), false);
    }
}
