package com.codex.biblioteca_api.config.auth;

import com.codex.biblioteca_api.model.RolUsuario;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.oauth2.jwt.Jwt;

/** Utilidades para extraer identidad y rol del token JWT autenticado. */
public final class JwtUtils {

    private JwtUtils() {
    }

    public static Long obtenerIdUsuario(Jwt jwt) {
        if (jwt != null) {
            Object claim = jwt.getClaim("idUsuario");
            if (claim instanceof Number numero) {
                return numero.longValue();
            }
        }
        throw new AccessDeniedException("Token sin identificador de usuario válido");
    }

    public static boolean esAdmin(Jwt jwt) {
        return jwt != null && RolUsuario.admin.name().equals(jwt.getClaimAsString("rol"));
    }
}
