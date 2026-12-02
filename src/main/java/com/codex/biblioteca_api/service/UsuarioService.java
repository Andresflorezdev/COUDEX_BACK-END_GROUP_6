package com.codex.biblioteca_api.service;

import com.codex.biblioteca_api.dto.PedidoResumenResponse;
import com.codex.biblioteca_api.dto.UsuarioCreateRequest;
import com.codex.biblioteca_api.dto.UsuarioResponse;
import com.codex.biblioteca_api.dto.UsuarioUpdateRequest;
import com.codex.biblioteca_api.exception.CorreoDuplicadoException;
import com.codex.biblioteca_api.exception.RecursoNoEncontradoException;
import com.codex.biblioteca_api.model.RolUsuario;
import com.codex.biblioteca_api.model.Usuario;
import com.codex.biblioteca_api.repository.PedidoUsuarioRepository;
import com.codex.biblioteca_api.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PedidoUsuarioRepository pedidoRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository,
                          PedidoUsuarioRepository pedidoRepository,
                          PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.pedidoRepository = pedidoRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UsuarioResponse crear(UsuarioCreateRequest req) {
        String correo = req.correo().trim().toLowerCase();
        if (usuarioRepository.existsByCorreo(correo)) {
            throw new CorreoDuplicadoException(correo);
        }

        Usuario u = new Usuario();
        u.setRol(req.rol() != null ? req.rol() : RolUsuario.user);
        u.setNombres(req.nombres().trim());
        u.setApellidos(req.apellidos().trim());
        u.setCorreo(correo);
        u.setTelefono(req.telefono());
        u.setPassword(passwordEncoder.encode(req.password())); // nunca en texto plano

        return UsuarioResponse.desde(usuarioRepository.save(u));
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponse> listarActivos() {
        return usuarioRepository.findByActivoTrue().stream()
                .map(UsuarioResponse::desde)
                .toList();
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

    @Transactional(readOnly = true)
    public List<PedidoResumenResponse> pedidosDe(Long idUsuario) {
        buscar(idUsuario); // lanza 404 si no existe
        return pedidoRepository.findByUsuarioIdUsuarioOrderByFechaPedidoDesc(idUsuario).stream()
                .map(PedidoResumenResponse::desde)
                .toList();
    }

    private Usuario buscar(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario " + id + " no encontrado"));
    }
}
