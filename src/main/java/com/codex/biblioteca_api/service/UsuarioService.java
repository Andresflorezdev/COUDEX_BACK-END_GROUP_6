package com.codex.biblioteca_api.service;

import com.codex.biblioteca_api.dto.UsuarioCreateRequest;
import com.codex.biblioteca_api.dto.UsuarioResponse;
import com.codex.biblioteca_api.dto.UsuarioUpdateRequest;
import com.codex.biblioteca_api.exception.CorreoDuplicadoException;
import com.codex.biblioteca_api.exception.RecursoNoEncontradoException;
import com.codex.biblioteca_api.model.RolUsuario;
import com.codex.biblioteca_api.model.Usuario;
import com.codex.biblioteca_api.repository.UsuarioRepository;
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

    @Transactional
    public UsuarioResponse crear(UsuarioCreateRequest req) {
        String correo = req.correo().trim().toLowerCase();
        if (usuarioRepository.existsByCorreo(correo)) {
            throw new CorreoDuplicadoException(correo);
        }

        Usuario u = new Usuario();
        if (req.rol() == null) {
            u.setRol(RolUsuario.user);
        } else {
            u.setRol(req.rol());
        }
        u.setNombres(req.nombres().trim());
        u.setApellidos(req.apellidos().trim());
        u.setCorreo(correo);
        u.setTelefono(req.telefono());
        u.setPassword(passwordEncoder.encode(req.password())); // nunca en texto plano

        return UsuarioResponse.desde(usuarioRepository.save(u));
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponse> listarActivos() {
        List<Usuario> usuarios = usuarioRepository.findByActivoTrue();
        List<UsuarioResponse> respuesta = new ArrayList<>();

        for (Usuario usuario : usuarios) {
            respuesta.add(UsuarioResponse.desde(usuario));
        }

        return respuesta;
    }

    @Transactional(readOnly = true)
    public UsuarioResponse obtener(Long id) {
        return UsuarioResponse.desde(buscar(id));
    }

    @Transactional
    public UsuarioResponse actualizar(Long id, UsuarioUpdateRequest req) {
        Usuario u = buscar(id);

        String correo = req.correo().trim().toLowerCase();
        if (!correo.equals(u.getCorreo()) && usuarioRepository.existsByCorreo(correo)) {
            throw new CorreoDuplicadoException(correo);
        }

        if (req.rol() != null) {
            u.setRol(req.rol());
        }
        u.setNombres(req.nombres().trim());
        u.setApellidos(req.apellidos().trim());
        u.setCorreo(correo);
        u.setTelefono(req.telefono());

        return UsuarioResponse.desde(u); // JPA guarda el cambio al cerrar la transacción
    }

    /** Borrado lógico: se conserva el historial de pedidos del usuario. */
    @Transactional
    public void desactivar(Long id) {
        buscar(id).setActivo(false);
    }

    private Usuario buscar(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario " + id + " no encontrado"));
    }
}
