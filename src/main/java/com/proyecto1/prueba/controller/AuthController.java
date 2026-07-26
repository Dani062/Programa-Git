package com.proyecto1.prueba.controller;

import com.proyecto1.prueba.model.LoginRequest;
import com.proyecto1.prueba.model.Usuario;
import com.proyecto1.prueba.services.AuthServices;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;

import jakarta.validation.Valid;
import java.util.HashMap;
import java.util.Map;


@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private AuthServices authService;

    // POST /auth/registro
    @PostMapping("/registro")
    public ResponseEntity<Map<String, String>> registrar(@Valid @RequestBody Usuario usuario) {
        Map<String, String> respuesta = new HashMap<>();
        if (authService.existeUsuario(usuario.getUsername())) {
            respuesta.put("mensaje", "El usuario ya se encuentra registrado");
            return ResponseEntity.status(HttpStatus.CONFLICT).body(respuesta);
        }
        authService.registrar(usuario);
        respuesta.put("mensaje", "Usuario registrado correctamente");
        return ResponseEntity.status(HttpStatus.CREATED).body(respuesta);
    }

    // POST /auth/login
    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(@Valid @RequestBody LoginRequest loginRequest) {
        Map<String, String> respuesta = new HashMap<>();
        boolean autenticado = authService.autenticar(
                loginRequest.getUsername(),
                loginRequest.getPassword()
        );
        if (autenticado) {
            respuesta.put("mensaje", "Autenticacion satisfactoria");
            return ResponseEntity.ok(respuesta);
        }
        respuesta.put("mensaje", "Error en la autenticacion: usuario o contrasena incorrectos");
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