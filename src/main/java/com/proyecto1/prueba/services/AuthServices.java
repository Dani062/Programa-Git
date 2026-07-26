package com.proyecto1.prueba.services;

import com.proyecto1.prueba.model.Usuario;

public interface AuthServices {
    Usuario registrar(Usuario usuario);
    boolean autenticar(String username, String password);
    boolean existeUsuario(String username);
}