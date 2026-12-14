package com.codex.biblioteca_api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Datos editables del perfil. ciudad, direccion y preferenciasLectoras son opcionales: si no se
 * envían (null) se conservan; si se envían vacíos se borran.
 */
public record UsuarioUpdateRequest(
        @NotBlank @Size(max = 100) String nombres,
        @NotBlank @Size(max = 100) String apellidos,
        @NotBlank @Email @Size(max = 100) String correo,
        @Pattern(regexp = "^(\\d{10})?$", message = "El teléfono debe tener 10 dígitos") String telefono,
        @Size(max = 100) String ciudad,
        @Size(max = 200) String direccion,
        @Size(max = 12) List<@Size(max = 40) String> preferenciasLectoras
) {
}
