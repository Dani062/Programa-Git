package com.proyecto1.prueba;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.jayway.jsonpath.JsonPath;
import com.proyecto1.prueba.repository.AprendizRepository;
import com.proyecto1.prueba.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Pruebas de integración de la API completa (controlador + servicio + BD H2).
 * Verifican las correcciones D01, D03, D07 y D09 de la evidencia EV02
 * y la autenticación con JWT (D11) de la actividad AA3.
 */
@SpringBootTest
@AutoConfigureMockMvc
class ApiIntegrationTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private AprendizRepository aprendizRepository;

    // Cada prueba empieza con la base de datos vacía
    @BeforeEach
    void limpiarBaseDeDatos() {
        aprendizRepository.deleteAll();
        usuarioRepository.deleteAll();
    }

    private static final String JSON = MediaType.APPLICATION_JSON_VALUE;

    /** Registra un usuario, inicia sesión y devuelve el encabezado Authorization. */
    private String bearer() throws Exception {
        mvc.perform(post("/auth/registro").contentType(JSON)
                .content("{\"username\":\"tester\",\"password\":\"clave123\"}"));
        String json = mvc.perform(post("/auth/login").contentType(JSON)
                        .content("{\"username\":\"tester\",\"password\":\"clave123\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String token = JsonPath.read(json, "$.token");
        return "Bearer " + token;
    }

    @Test
    void healthRespondeOk() throws Exception {
        mvc.perform(get("/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("ok"));
    }

    @Test
    void registroGuardaHashYLoginFunciona() throws Exception {
        mvc.perform(post("/auth/registro").contentType(JSON)
                        .content("{\"username\":\"admin\",\"password\":\"clave123\"}"))
                .andExpect(status().isCreated());

        // La contraseña no queda en texto plano en la BD (D01)
        String guardada = usuarioRepository.findByUsername("admin").orElseThrow().getPassword();
        org.junit.jupiter.api.Assertions.assertTrue(guardada.startsWith("$2"));

        mvc.perform(post("/auth/login").contentType(JSON)
                        .content("{\"username\":\"admin\",\"password\":\"clave123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mensaje").value("Autenticación satisfactoria"))
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.tipo").value("Bearer"));
    }

    @Test
    void registroDuplicadoResponde409() throws Exception {
        String body = "{\"username\":\"admin\",\"password\":\"clave123\"}";
        mvc.perform(post("/auth/registro").contentType(JSON).content(body)).andExpect(status().isCreated());
        mvc.perform(post("/auth/registro").contentType(JSON).content(body))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensaje").value("El usuario ya se encuentra registrado"));
    }

    @Test
    void loginIncorrectoResponde401ConTildes() throws Exception {
        mvc.perform(post("/auth/login").contentType(JSON)
                        .content("{\"username\":\"nadie\",\"password\":\"clave123\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.mensaje", containsString("contraseña")));
    }

    @Test
    void crudDeAprendiz() throws Exception {
        String auth = bearer();
        String ana = "{\"idapr\":1001,\"nombre\":\"Ana\",\"apellido\":\"Gómez\",\"email\":\"ana@correo.com\"}";
        mvc.perform(post("/aprendiz/nuevo").header("Authorization", auth).contentType(JSON).content(ana)).andExpect(status().isCreated());
        mvc.perform(post("/aprendiz/nuevo").header("Authorization", auth).contentType(JSON).content(ana)).andExpect(status().isConflict());

        mvc.perform(get("/aprendiz/mostrar").header("Authorization", auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        mvc.perform(post("/aprendiz/modificar").header("Authorization", auth).contentType(JSON)
                        .content("{\"idapr\":1001,\"nombre\":\"Ana María\",\"apellido\":\"Gómez\",\"email\":\"ana@correo.com\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Ana María"));

        mvc.perform(delete("/aprendiz/eliminar/1001").header("Authorization", auth)).andExpect(status().isNoContent());
        mvc.perform(delete("/aprendiz/eliminar/1001").header("Authorization", auth)).andExpect(status().isNotFound());
    }

    @Test
    void modificarAprendizInexistenteResponde404() throws Exception {
        mvc.perform(post("/aprendiz/modificar").header("Authorization", bearer()).contentType(JSON)
                        .content("{\"idapr\":9999,\"nombre\":\"No\",\"apellido\":\"Existe\",\"email\":\"no@existe.com\"}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void validacionDevuelveMensajesPorCampo() throws Exception {
        mvc.perform(post("/aprendiz/nuevo").header("Authorization", bearer()).contentType(JSON)
                        .content("{\"idapr\":5,\"nombre\":\"\",\"apellido\":\"Pérez\",\"email\":\"malo\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.email").value("El correo electrónico no tiene un formato válido"));
    }

    @Test
    void aprendicesSinTokenResponden401() throws Exception {
        mvc.perform(get("/aprendiz/mostrar"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.mensaje", containsString("Sesión no válida")));
        mvc.perform(delete("/aprendiz/eliminar/1")).andExpect(status().isUnauthorized());
    }

    @Test
    void tokenInvalidoResponde401() throws Exception {
        mvc.perform(get("/aprendiz/mostrar").header("Authorization", "Bearer token.falso.123"))
                .andExpect(status().isUnauthorized());
        mvc.perform(get("/aprendiz/mostrar").header("Authorization", "Basic dXN1YXJpbzpjbGF2ZQ=="))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void corsSoloPermiteOrigenesConfigurados() throws Exception {
        mvc.perform(options("/aprendiz/mostrar")
                        .header("Origin", "http://localhost:5500")
                        .header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5500"));

        mvc.perform(options("/aprendiz/mostrar")
                        .header("Origin", "https://sitio-malicioso.com")
                        .header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isForbidden());
    }
}
