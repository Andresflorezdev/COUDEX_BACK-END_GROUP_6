package com.codex.biblioteca_api.dto;

import com.codex.biblioteca_api.model.RolUsuario;
import com.codex.biblioteca_api.model.Usuario;

import java.time.LocalDateTime;

public record UsuarioResponse(
        Long idUsuario,
        RolUsuario rol,
        String nombres,
        String apellidos,
        String correo,
        String telefono,
        LocalDateTime fechaRegistro,
        Boolean activo
) {
    public static UsuarioResponse desde(Usuario u) {
        return new UsuarioResponse(
                u.getIdUsuario(), u.getRol(), u.getNombres(), u.getApellidos(),
                u.getCorreo(), u.getTelefono(), u.getFechaRegistro(), u.getActivo());
    }
}
