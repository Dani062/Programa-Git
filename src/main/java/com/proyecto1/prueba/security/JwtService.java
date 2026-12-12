package com.proyecto1.prueba.security;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Date;
import java.util.Optional;
import javax.crypto.SecretKey;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Genera y valida los tokens JWT que identifican a un usuario autenticado
 * (corrige D11). El token se firma con HMAC-SHA y caduca a las 8 horas
 * por defecto.
 *
 * La clave se lee de la variable de entorno JWT_SECRET (mínimo 32
 * caracteres). Si no está definida se genera una clave aleatoria al
 * arrancar: funciona, pero los tokens dejan de servir cada vez que el
 * servidor se reinicia, por eso en producción se debe definir JWT_SECRET.
 */
@Service
public class JwtService {

    private static final Logger log = LoggerFactory.getLogger(JwtService.class);

    private final SecretKey clave;
    private final long minutosDeVigencia;

    public JwtService(@Value("${app.jwt.secret:}") String secreto,
                      @Value("${app.jwt.expiration-minutes:480}") long minutosDeVigencia) {
        if (secreto == null || secreto.length() < 32) {
            byte[] aleatorio = new byte[48];
            new SecureRandom().nextBytes(aleatorio);
            this.clave = Keys.hmacShaKeyFor(aleatorio);
            log.warn("JWT_SECRET no está definida o es muy corta: se usa una clave temporal. "
                    + "Los tokens dejarán de ser válidos cuando el servidor se reinicie.");
        } else {
            this.clave = Keys.hmacShaKeyFor(secreto.getBytes(StandardCharsets.UTF_8));
        }
        this.minutosDeVigencia = minutosDeVigencia;
    }

    /** Crea un token firmado para el usuario indicado. */
    public String generarToken(String username) {
        Date ahora = new Date();
        Date vence = new Date(ahora.getTime() + minutosDeVigencia * 60_000L);
        return Jwts.builder()
                .subject(username)
                .issuedAt(ahora)
                .expiration(vence)
                .signWith(clave)
                .compact();
    }

    /**
     * Devuelve el usuario del token si la firma es válida y no ha vencido;
     * en cualquier otro caso devuelve Optional vacío.
     */
    public Optional<String> validarToken(String token) {
        try {
            String usuario = Jwts.parser()
                    .verifyWith(clave)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload()
                    .getSubject();
            return Optional.ofNullable(usuario);
        } catch (JwtException | IllegalArgumentException e) {
            return Optional.empty();
        }
    }

    public long getMinutosDeVigencia() {
        return minutosDeVigencia;
    }
}
