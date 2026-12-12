package com.proyecto1.prueba.config;

import com.proyecto1.prueba.security.JwtAuthFilter;
import com.proyecto1.prueba.security.JwtService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Configuración general de la API.
 *
 * - CORS (corrige D03): antes cada controlador tenía @CrossOrigin("*"), que
 *   permitía que cualquier página web llamara la API. Ahora solo se aceptan
 *   los orígenes definidos en app.cors.allowed-origins.
 * - PasswordEncoder (corrige D01): BCrypt para guardar las contraseñas.
 * - Filtro JWT (corrige D11): los servicios /aprendiz/* exigen un token válido.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Value("${app.cors.allowed-origins}")
    private String[] allowedOrigins;

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOrigins(allowedOrigins)
                .allowedMethods("GET", "POST", "DELETE", "OPTIONS")
                .allowedHeaders("Content-Type", "Authorization");
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public FilterRegistrationBean<JwtAuthFilter> filtroJwt(JwtService jwtService) {
        FilterRegistrationBean<JwtAuthFilter> registro = new FilterRegistrationBean<>(new JwtAuthFilter(jwtService));
        registro.addUrlPatterns("/aprendiz/*");
        registro.setName("filtroJwt");
        return registro;
    }
}
