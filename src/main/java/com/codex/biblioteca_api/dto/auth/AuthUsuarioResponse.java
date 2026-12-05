package com.codex.biblioteca_api.dto.auth;

import com.codex.biblioteca_api.model.RolUsuario;
import com.codex.biblioteca_api.model.Usuario;

import java.time.LocalDateTime;

public record AuthUsuarioResponse(
        Long idUsuario,
        RolUsuario rol,
        String nombres,
        String apellidos,
        String correo,
        String telefono,
        LocalDateTime fechaRegistro,
        Boolean activo
) {
    public static AuthUsuarioResponse desde(Usuario usuario) {
        return new AuthUsuarioResponse(
                usuario.getIdUsuario(),
                usuario.getRol(),
                usuario.getNombres(),
                usuario.getApellidos(),
                usuario.getCorreo(),
                usuario.getTelefono(),
                usuario.getFechaRegistro(),
                usuario.getActivo()
        );
    }
}
