package com.proyecto1.prueba.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Optional;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Filtro que protege los servicios de aprendices (corrige D11).
 *
 * Cada petición a /aprendiz/* debe traer el encabezado
 * «Authorization: Bearer <token>» con un token válido emitido por
 * POST /auth/login. Si falta o no es válido, responde 401 y la petición
 * no llega al controlador.
 *
 * Las peticiones OPTIONS (verificación previa de CORS del navegador) pasan
 * sin token, porque el navegador nunca las envía con credenciales.
 */
public class JwtAuthFilter extends OncePerRequestFilter {

    public static final String ATRIBUTO_USUARIO = "usuarioAutenticado";
    private static final String PREFIJO = "Bearer ";

    private final JwtService jwtService;

    public JwtAuthFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            chain.doFilter(request, response);
            return;
        }

        String encabezado = request.getHeader("Authorization");
        if (encabezado != null && encabezado.startsWith(PREFIJO)) {
            Optional<String> usuario = jwtService.validarToken(encabezado.substring(PREFIJO.length()).trim());
            if (usuario.isPresent()) {
                request.setAttribute(ATRIBUTO_USUARIO, usuario.get());
                chain.doFilter(request, response);
                return;
            }
        }

        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"mensaje\":\"Sesión no válida o expirada. Inicia sesión de nuevo.\"}");
    }
}
