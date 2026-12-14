package com.codex.biblioteca_api.dto;

import com.codex.biblioteca_api.model.RolUsuario;
import com.codex.biblioteca_api.model.Usuario;

import java.time.LocalDateTime;
import java.util.List;

public record UsuarioResponse(
        Long idUsuario,
        RolUsuario rol,
        String nombres,
        String apellidos,
        String correo,
        String telefono,
        String ciudad,
        String direccion,
        List<String> preferenciasLectoras,
        LocalDateTime fechaRegistro,
        Boolean activo,
        Long totalPedidos
) {
    public static UsuarioResponse desde(Usuario u) {
        return desde(u, null);
    }

    public static UsuarioResponse desde(Usuario u, Long totalPedidos) {
        return new UsuarioResponse(
                u.getIdUsuario(), u.getRol(), u.getNombres(), u.getApellidos(),
                u.getCorreo(), u.getTelefono(), u.getCiudad(), u.getDireccion(),
                separarPreferencias(u.getPreferenciasLectoras()),
                u.getFechaRegistro(), u.getActivo(), totalPedidos);
    }

    private static List<String> separarPreferencias(String texto) {
        if (texto == null || texto.isBlank()) {
            return List.of();
        }
        return java.util.Arrays.stream(texto.split(","))
                .map(String::trim)
                .filter(valor -> !valor.isEmpty())
                .toList();
    }
}
