package com.codex.biblioteca_api.service;

import com.codex.biblioteca_api.dto.AdminCrearUsuarioRequest;
import com.codex.biblioteca_api.dto.CambiarPasswordRequest;
import com.codex.biblioteca_api.dto.UsuarioCreadoResponse;
import com.codex.biblioteca_api.dto.UsuarioResponse;
import com.codex.biblioteca_api.dto.UsuarioUpdateRequest;
import com.codex.biblioteca_api.exception.CorreoDuplicadoException;
import com.codex.biblioteca_api.exception.RecursoNoEncontradoException;
import com.codex.biblioteca_api.model.Usuario;
import com.codex.biblioteca_api.repository.PedidoUsuarioRepository;
import com.codex.biblioteca_api.repository.UsuarioRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final PedidoUsuarioRepository pedidoRepository;
    private final SecureRandom azar = new SecureRandom();

    public UsuarioService(UsuarioRepository usuarioRepository,
                          PasswordEncoder passwordEncoder,
                          PedidoUsuarioRepository pedidoRepository) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.pedidoRepository = pedidoRepository;
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponse> listar(Boolean activo) {
        List<Usuario> usuarios;
        if (activo == null) {
            usuarios = usuarioRepository.findAll();
        } else {
            usuarios = usuarioRepository.findByActivo(activo);
        }

        Map<Long, Long> pedidosPorUsuario = new HashMap<>();
        for (Object[] fila : pedidoRepository.contarPedidosPorUsuario()) {
            pedidosPorUsuario.put(((Number) fila[0]).longValue(), ((Number) fila[1]).longValue());
        }
        List<UsuarioResponse> respuesta = new ArrayList<>();
        for (Usuario usuario : usuarios) {
            respuesta.add(UsuarioResponse.desde(usuario, pedidosPorUsuario.getOrDefault(usuario.getIdUsuario(), 0L)));
        }
        return respuesta;
    }

    /** Alta administrativa de una cuenta (cliente o administrador). */
    @Transactional
    public UsuarioCreadoResponse crearComoAdmin(AdminCrearUsuarioRequest req) {
        String correo = req.correo().trim().toLowerCase();
        if (usuarioRepository.existsByCorreo(correo)) {
            throw new CorreoDuplicadoException(correo);
        }
        boolean generada = req.password() == null || req.password().isBlank();
        String password = generada ? generarPasswordTemporal() : req.password();

        Usuario u = new Usuario();
        u.setRol(req.rol());
        u.setNombres(req.nombres().trim());
        u.setApellidos(req.apellidos().trim());
        u.setCorreo(correo);
        u.setTelefono(normalizarTelefono(req.telefono()));
        u.setCiudad(normalizarTexto(req.ciudad()));
        u.setPassword(passwordEncoder.encode(password));
        Usuario guardado = usuarioRepository.save(u);
        return new UsuarioCreadoResponse(UsuarioResponse.desde(guardado, 0L), generada ? password : null);
    }

    private String generarPasswordTemporal() {
        String letras = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnpqrstuvwxyz";
        String numeros = "23456789";
        String todo = letras + numeros;
        StringBuilder sb = new StringBuilder();
        sb.append(letras.charAt(azar.nextInt(letras.length())));
        sb.append(numeros.charAt(azar.nextInt(numeros.length())));
        for (int i = 0; i < 10; i++) {
            sb.append(todo.charAt(azar.nextInt(todo.length())));
        }
        return sb.toString();
    }

    private String normalizarTexto(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        return valor.trim();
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
        // Los campos opcionales solo cambian si llegan en la solicitud.
        if (req.ciudad() != null) {
            u.setCiudad(normalizarTexto(req.ciudad()));
        }
        if (req.direccion() != null) {
            u.setDireccion(normalizarTexto(req.direccion()));
        }
        if (req.preferenciasLectoras() != null) {
            u.setPreferenciasLectoras(req.preferenciasLectoras().isEmpty() ? null
                    : String.join(",", req.preferenciasLectoras().stream().map(String::trim)
                            .filter(valor -> !valor.isEmpty()).toList()));
        }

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

    /** Un administrador desactiva otra cuenta; no puede desactivar la suya para no quedarse sin acceso. */
    @Transactional
    public UsuarioResponse desactivarComoAdmin(Long id, Long callerId) {
        if (id.equals(callerId)) {
            throw new IllegalArgumentException("No puedes desactivar tu propia cuenta desde el panel");
        }
        Usuario u = buscar(id);
        u.setActivo(false);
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
