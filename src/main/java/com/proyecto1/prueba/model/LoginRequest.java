package com.proyecto1.prueba.model;

import jakarta.validation.constraints.NotBlank;

// DTO que representa los datos que llegan en el cuerpo
// de la petición del servicio de inicio de sesión (login)
public class LoginRequest {

    @NotBlank(message = "El usuario es obligatorio")
    private String username;

    @NotBlank(message = "La contraseña es obligatoria")
    private String password;

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}