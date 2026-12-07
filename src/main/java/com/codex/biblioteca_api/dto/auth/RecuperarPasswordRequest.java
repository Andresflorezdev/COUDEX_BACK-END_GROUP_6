package com.codex.biblioteca_api.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import io.swagger.v3.oas.annotations.media.Schema;

public record RecuperarPasswordRequest(
        @NotBlank(message = "El correo es obligatorio")
        @Email(message = "El correo no tiene un formato válido")
        @Size(max = 100, message = "El correo no puede superar 100 caracteres")
        String correo,

        @NotBlank(message = "La nueva contraseña es obligatoria")
        @Size(min = 8, max = 72, message = "La contraseña debe tener entre 8 y 72 caracteres")
        @Pattern(regexp = "^(?=.*\\p{L})(?=.*\\d).+$",
                message = "La contraseña debe incluir al menos una letra y un número")
        @Schema(example = "Contraseña")
        String passwordNueva,

        @NotBlank(message = "La confirmación de la contraseña es obligatoria")
        @Size(max = 72, message = "La confirmación no puede superar 72 caracteres")
        @Schema(example = "Contraseña")
        String confirmarPassword
) {}
