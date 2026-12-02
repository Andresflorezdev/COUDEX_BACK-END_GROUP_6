package com.codex.biblioteca_api.dto;

import com.codex.biblioteca_api.model.RolUsuario;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UsuarioCreateRequest(
        RolUsuario rol,
        @NotBlank @Size(max = 100) String nombres,
        @NotBlank @Size(max = 100) String apellidos,
        @NotBlank @Email @Size(max = 100) String correo,
        @Pattern(regexp = "^\\d{10}$", message = "El teléfono debe tener 10 dígitos") String telefono,
        @NotBlank @Size(min = 6, max = 72) String password
) {}
