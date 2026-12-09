package com.codex.biblioteca_api.service.auth;

import com.codex.biblioteca_api.model.Usuario;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import com.codex.biblioteca_api.exception.auth.CredencialesInvalidasException;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Service
public class TokenService {

    private final JwtEncoder jwtEncoder;
    private final JwtDecoder refreshJwtDecoder;
    private final long minutos;
    private final long diasRefresh;

    public TokenService(JwtEncoder jwtEncoder,
                        @Qualifier("refreshJwtDecoder") JwtDecoder refreshJwtDecoder,
                        @Value("${jwt.minutos}") long minutos,
                        @Value("${jwt.refresh-dias:30}") long diasRefresh) {
        this.jwtEncoder = jwtEncoder;
        this.refreshJwtDecoder = refreshJwtDecoder;
        this.minutos = minutos;
        this.diasRefresh = diasRefresh;
    }

    public String generar(Usuario usuario) {
        Instant ahora = Instant.now();
        JwtClaimsSet datos = JwtClaimsSet.builder()
                .subject(usuario.getCorreo())
                .claim("tokenType", "access")
                .claim("rol", usuario.getRol().name())
                .claim("idUsuario", usuario.getIdUsuario())
                .issuedAt(ahora)
                .expiresAt(ahora.plus(minutos, ChronoUnit.MINUTES))
                .build();
        return codificar(datos);
    }

    public String generarRefresh(Usuario usuario) {
        Instant ahora = Instant.now();
        JwtClaimsSet datos = JwtClaimsSet.builder()
                .subject(usuario.getCorreo())
                .claim("tokenType", "refresh")
                .id(UUID.randomUUID().toString())
                .issuedAt(ahora)
                .expiresAt(ahora.plus(diasRefresh, ChronoUnit.DAYS))
                .build();
        return codificar(datos);
    }

    public String validarRefresh(String token) {
        try {
            Jwt jwt = refreshJwtDecoder.decode(token);
            return jwt.getSubject();
        } catch (JwtException ex) {
            throw new CredencialesInvalidasException("Refresh token inválido o expirado");
        }
    }

    private String codificar(JwtClaimsSet datos) {
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        return jwtEncoder.encode(JwtEncoderParameters.from(header, datos)).getTokenValue();
    }
}
