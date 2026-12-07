package com.codex.biblioteca_api.service;

import com.codex.biblioteca_api.dto.CambiarPasswordRequest;
import com.codex.biblioteca_api.dto.UsuarioResponse;
import com.codex.biblioteca_api.dto.UsuarioUpdateRequest;
import com.codex.biblioteca_api.exception.CorreoDuplicadoException;
import com.codex.biblioteca_api.exception.RecursoNoEncontradoException;
import com.codex.biblioteca_api.model.Usuario;
import com.codex.biblioteca_api.repository.UsuarioRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponse> listar(Boolean activo) {
        List<Usuario> usuarios;
        if (activo == null) {
            usuarios = usuarioRepository.findAll();
        } else {
            usuarios = usuarioRepository.findByActivo(activo);
        }

        List<UsuarioResponse> respuesta = new ArrayList<>();
        for (Usuario usuario : usuarios) {
            respuesta.add(UsuarioResponse.desde(usuario));
        }
        return respuesta;
    }

    @Transactional(readOnly = true)
    public UsuarioResponse obtener(Long id, Long callerId, boolean esAdmin) {
        validarAcceso(id, callerId, esAdmin);
        return UsuarioResponse.desde(buscar(id));
    }

    @Transactional
    public UsuarioResponse actualizar(Long id, UsuarioUpdateRequest req, Long callerId, boolean esAdmin) {
        validarAcceso(id, callerId, esAdmin);
        Usuario u = buscar(id);

        String correo = req.correo().trim().toLowerCase();
        if (!correo.equals(u.getCorreo()) && usuarioRepository.existsByCorreo(correo)) {
            throw new CorreoDuplicadoException(correo);
        }

        // El rol no se modifica desde endpoints para mantener la asignación de admin solo en BD.
        u.setNombres(req.nombres().trim());
        u.setApellidos(req.apellidos().trim());
        u.setCorreo(correo);
        u.setTelefono(normalizarTelefono(req.telefono()));

        return UsuarioResponse.desde(u);
    }

    @Transactional
    public void cambiarPassword(Long id, CambiarPasswordRequest req, Long callerId, boolean esAdmin) {
        validarAcceso(id, callerId, esAdmin);
        validarConfirmacionPassword(req.passwordNueva(), req.confirmarPassword());
        Usuario u = buscar(id);
        u.setPassword(passwordEncoder.encode(req.passwordNueva()));
    }

    @Transactional
    public UsuarioResponse activar(Long id) {
        Usuario u = buscar(id);
        u.setActivo(true);
        return UsuarioResponse.desde(u);
    }

    /** Borrado lógico: se conserva el historial de pedidos del usuario. */
    @Transactional
    public UsuarioResponse desactivar(Long id, Long callerId, boolean esAdmin) {
        validarAcceso(id, callerId, esAdmin);
        Usuario u = buscar(id);
        u.setActivo(false);
        return UsuarioResponse.desde(u);
    }

    private void validarAcceso(Long idObjetivo, Long callerId, boolean esAdmin) {
        if (!esAdmin && !idObjetivo.equals(callerId)) {
            throw new AccessDeniedException("No tienes permisos para acceder o modificar otro usuario");
        }
    }

    private String normalizarTelefono(String telefono) {
        if (telefono == null || telefono.isBlank()) {
            return null;
        }
        return telefono.trim();
    }

    private void validarConfirmacionPassword(String passwordNueva, String confirmarPassword) {
        if (!passwordNueva.equals(confirmarPassword)) {
            throw new IllegalArgumentException("La nueva contraseña y su confirmación no coinciden");
        }
    }

    private Usuario buscar(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario " + id + " no encontrado"));
    }
}
