package com.proyecto1.prueba.controller;

import com.proyecto1.prueba.model.LoginRequest;
import com.proyecto1.prueba.model.Usuario;
import com.proyecto1.prueba.security.JwtService;
import com.proyecto1.prueba.services.AuthServices;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;

import jakarta.validation.Valid;
import java.util.HashMap;
import java.util.Map;

// CORS ya no se abre aquí con @CrossOrigin("*"): se configura en WebConfig (D03)
@RestController
@RequestMapping("/auth")
public class AuthController {

    private static final String MSG_DUPLICADO = "El usuario ya se encuentra registrado";

    @Autowired
    private AuthServices authService;

    @Autowired
    private JwtService jwtService;

    // POST /auth/registro
    @PostMapping("/registro")
    public ResponseEntity<Map<String, String>> registrar(@Valid @RequestBody Usuario usuario) {
        Map<String, String> respuesta = new HashMap<>();
        if (authService.existeUsuario(usuario.getUsername())) {
            respuesta.put("mensaje", MSG_DUPLICADO);
            return ResponseEntity.status(HttpStatus.CONFLICT).body(respuesta);
        }
        try {
            authService.registrar(usuario);
        } catch (DataIntegrityViolationException e) {
            // Dos registros simultáneos con el mismo usuario: la restricción UNIQUE
            // de la BD rechaza el segundo y se responde 409 en lugar de 500 (D06).
            respuesta.put("mensaje", MSG_DUPLICADO);
            return ResponseEntity.status(HttpStatus.CONFLICT).body(respuesta);
        }
        respuesta.put("mensaje", "Usuario registrado correctamente");
        return ResponseEntity.status(HttpStatus.CREATED).body(respuesta);
    }

    // POST /auth/login
    // Si las credenciales son correctas devuelve un token JWT (corrige D11) que
    // la app debe enviar en el encabezado Authorization de los servicios /aprendiz.
    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(@Valid @RequestBody LoginRequest loginRequest) {
        Map<String, String> respuesta = new HashMap<>();
        boolean autenticado = authService.autenticar(
                loginRequest.getUsername(),
                loginRequest.getPassword()
        );
        if (autenticado) {
            respuesta.put("mensaje", "Autenticación satisfactoria");
            respuesta.put("token", jwtService.generarToken(loginRequest.getUsername()));
            respuesta.put("tipo", "Bearer");
            respuesta.put("expiraEnMinutos", String.valueOf(jwtService.getMinutosDeVigencia()));
            return ResponseEntity.ok(respuesta);
        }
        respuesta.put("mensaje", "Error en la autenticación: usuario o contraseña incorrectos");
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(respuesta);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidationErrors(MethodArgumentNotValidException ex) {
        Map<String, String> errores = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error ->
                errores.put(error.getField(), error.getDefaultMessage())
        );
        return ResponseEntity.badRequest().body(errores);
    }
}
