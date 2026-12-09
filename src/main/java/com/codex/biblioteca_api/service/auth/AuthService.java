package com.codex.biblioteca_api.service.auth;

import com.codex.biblioteca_api.dto.auth.LoginRequest;
import com.codex.biblioteca_api.dto.auth.RecuperarPasswordRequest;
import com.codex.biblioteca_api.dto.auth.RegistroRequest;
import com.codex.biblioteca_api.dto.auth.RefreshTokenRequest;
import com.codex.biblioteca_api.dto.auth.TokenResponse;
import com.codex.biblioteca_api.exception.CorreoDuplicadoException;
import com.codex.biblioteca_api.exception.auth.CredencialesInvalidasException;
import com.codex.biblioteca_api.exception.RecursoNoEncontradoException;
import com.codex.biblioteca_api.model.RolUsuario;
import com.codex.biblioteca_api.model.Usuario;
import com.codex.biblioteca_api.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;

    public AuthService(UsuarioRepository usuarioRepository,
                       PasswordEncoder passwordEncoder,
                       TokenService tokenService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
    }

    public Usuario registrar(RegistroRequest request) {
        String correo = request.correo().trim().toLowerCase();
        if (usuarioRepository.existsByCorreo(correo)) {
            throw new CorreoDuplicadoException("Ya existe una cuenta con el correo " + correo);
        }

        String telefono;
        if (request.telefono() == null || request.telefono().isBlank()) {
            telefono = null;
        } else {
            telefono = request.telefono().trim();
        }

        Usuario usuario = new Usuario();
        usuario.setNombres(request.nombres().trim());
        usuario.setApellidos(request.apellidos().trim());
        usuario.setCorreo(correo);
        usuario.setTelefono(telefono);
        usuario.setPassword(passwordEncoder.encode(request.password()));
        usuario.setRol(RolUsuario.user);
        usuario.setActivo(true);

        return usuarioRepository.save(usuario);
    }

    @Transactional
    public TokenResponse login(LoginRequest request) {
        String correo = request.correo().trim().toLowerCase();
        Optional<Usuario> usuarioOpt = usuarioRepository.findByCorreo(correo);
        if (usuarioOpt.isEmpty()) {
            throw new CredencialesInvalidasException();
        }

        Usuario usuario = usuarioOpt.get();
        if (Boolean.FALSE.equals(usuario.getActivo())) {
            throw new CredencialesInvalidasException();
        }

        if (!passwordEncoder.matches(request.password(), usuario.getPassword())) {
            throw new CredencialesInvalidasException();
        }

        return emitirTokens(usuario);
    }

    @Transactional
    public TokenResponse refrescar(RefreshTokenRequest request) {
        String correo = tokenService.validarRefresh(request.refreshToken());
        Usuario usuario = usuarioRepository.findByCorreo(correo)
                .filter(u -> !Boolean.FALSE.equals(u.getActivo()))
                .orElseThrow(() -> new CredencialesInvalidasException("Refresh token inválido o cuenta inactiva"));
        return emitirTokens(usuario);
    }

    private TokenResponse emitirTokens(Usuario usuario) {
        return new TokenResponse(tokenService.generar(usuario), tokenService.generarRefresh(usuario));
    }

    @Transactional
    public void recuperarPassword(RecuperarPasswordRequest request) {
        if (!request.passwordNueva().equals(request.confirmarPassword())) {
            throw new IllegalArgumentException("La nueva contraseña y su confirmación no coinciden");
        }

        String correo = request.correo().trim().toLowerCase();
        usuarioRepository.findByCorreo(correo).ifPresent(usuario ->
                usuario.setPassword(passwordEncoder.encode(request.passwordNueva())));
    }

    public Usuario buscarPorCorreo(String correo) {
        String correoNormalizado = correo.trim().toLowerCase();
        Optional<Usuario> usuarioOpt = usuarioRepository.findByCorreo(correoNormalizado);
        if (usuarioOpt.isEmpty()) {
            throw new RecursoNoEncontradoException("No existe una cuenta con el correo " + correoNormalizado);
        }
        return usuarioOpt.get();
    }
}
