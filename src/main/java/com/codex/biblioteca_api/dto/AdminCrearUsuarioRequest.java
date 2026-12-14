package com.codex.biblioteca_api.dto;

import com.codex.biblioteca_api.model.RolUsuario;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Alta de una cuenta hecha por un administrador. Si no se envía contraseña, el servidor genera una
 * temporal y la devuelve una única vez en la respuesta.
 */
public record AdminCrearUsuarioRequest(
        @NotBlank @Size(max = 100) String nombres,
        @NotBlank @Size(max = 100) String apellidos,
        @NotBlank @Email @Size(max = 100) String correo,
        @Pattern(regexp = "^(\\d{10})?$", message = "El teléfono debe tener 10 dígitos") String telefono,
        @Size(max = 100) String ciudad,
        @NotNull(message = "El rol es obligatorio") RolUsuario rol,
        @Size(min = 8, max = 72, message = "La contraseña debe tener entre 8 y 72 caracteres")
        @Pattern(regexp = "^(?=.*\\p{L})(?=.*\\d).+$",
                message = "La contraseña debe incluir al menos una letra y un número") String password
) {
}
