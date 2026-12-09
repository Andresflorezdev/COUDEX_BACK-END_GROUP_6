package com.codex.biblioteca_api.controller.auth;

import com.codex.biblioteca_api.dto.auth.AuthUsuarioResponse;
import com.codex.biblioteca_api.dto.auth.LoginRequest;
import com.codex.biblioteca_api.dto.auth.RefreshTokenRequest;
import com.codex.biblioteca_api.dto.auth.RecuperarPasswordRequest;
import com.codex.biblioteca_api.dto.auth.RegistroRequest;
import com.codex.biblioteca_api.dto.auth.TokenResponse;
import com.codex.biblioteca_api.model.Usuario;
import com.codex.biblioteca_api.service.auth.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Autenticación", description = "Registro de usuarios e inicio de sesión con JWT")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/registro")
    @Operation(summary = "Público: registra una cuenta de usuario (no requiere sesión)")
    public ResponseEntity<AuthUsuarioResponse> registrar(@Valid @RequestBody RegistroRequest request) {
        Usuario creado = authService.registrar(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(AuthUsuarioResponse.desde(creado));
    }

    @PostMapping("/login")
    @Operation(summary = "Público: inicia sesión y devuelve un token JWT (no requiere sesión)")
    public ResponseEntity<TokenResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/refresh")
    @Operation(summary = "Renueva el JWT usando el refresh token")
    public ResponseEntity<TokenResponse> refrescar(@Valid @RequestBody RefreshTokenRequest request) {
        return ResponseEntity.ok(authService.refrescar(request));
    }

    @PostMapping("/recuperar-password")
    @Operation(summary = "Recupera la contraseña usando el correo asociado a la cuenta (público)")
    public ResponseEntity<Map<String, String>> recuperarPassword(
            @Valid @RequestBody RecuperarPasswordRequest request) {
        authService.recuperarPassword(request);
        return ResponseEntity.accepted().body(Map.of(
                "message", "Si la solicitud corresponde a una cuenta, se procesó correctamente"));
    }

    @GetMapping("/me")
    @Operation(summary = "Obtiene el perfil actual (requiere sesión)")
    public ResponseEntity<AuthUsuarioResponse> perfilActual(@AuthenticationPrincipal Jwt jwt) {
        Usuario usuario = authService.buscarPorCorreo(jwt.getSubject());
        return ResponseEntity.ok(AuthUsuarioResponse.desde(usuario));
    }
}
