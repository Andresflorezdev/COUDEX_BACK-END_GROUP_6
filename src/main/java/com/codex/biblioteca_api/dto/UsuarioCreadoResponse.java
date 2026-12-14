package com.codex.biblioteca_api.dto;

/** Respuesta del alta administrativa. passwordTemporal solo viene cuando la generó el servidor. */
public record UsuarioCreadoResponse(UsuarioResponse usuario, String passwordTemporal) {
}
