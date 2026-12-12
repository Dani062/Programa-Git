package com.proyecto1.prueba.security;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

/** Pruebas unitarias del servicio de tokens JWT (corrección D11). */
class JwtServiceTest {

    private static final String SECRETO = "clave-solo-para-pruebas-automaticas-0123456789";

    @Test
    void tokenValidoDevuelveElUsuario() {
        JwtService servicio = new JwtService(SECRETO, 60);
        String token = servicio.generarToken("daniela");

        assertEquals("daniela", servicio.validarToken(token).orElseThrow());
    }

    @Test
    void tokenAlteradoNoEsValido() {
        JwtService servicio = new JwtService(SECRETO, 60);
        String token = servicio.generarToken("daniela");
        String alterado = token.substring(0, token.length() - 2) + (token.endsWith("AA") ? "BB" : "AA");

        assertTrue(servicio.validarToken(alterado).isEmpty());
    }

    @Test
    void tokenFirmadoConOtraClaveNoEsValido() {
        String token = new JwtService(SECRETO, 60).generarToken("daniela");
        JwtService otro = new JwtService("otra-clave-distinta-para-la-prueba-9876543210", 60);

        assertTrue(otro.validarToken(token).isEmpty());
    }

    @Test
    void tokenVencidoNoEsValido() {
        JwtService servicio = new JwtService(SECRETO, -1);
        String token = servicio.generarToken("daniela");

        assertTrue(servicio.validarToken(token).isEmpty());
    }

    @Test
    void textoQueNoEsTokenNoEsValido() {
        JwtService servicio = new JwtService(SECRETO, 60);

        assertTrue(servicio.validarToken("esto-no-es-un-token").isEmpty());
        assertTrue(servicio.validarToken("").isEmpty());
    }
}
