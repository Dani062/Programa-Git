package com.proyecto1.prueba.services;

import com.proyecto1.prueba.model.Usuario;
import com.proyecto1.prueba.repository.UsuarioRepository;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AuthServicesImpl implements AuthServices {

    @Autowired
    private UsuarioRepository usuarioRepository;

    // REGISTRO: guarda un nuevo usuario en la base de datos
    @Override
    public Usuario registrar(Usuario usuario) {
        return usuarioRepository.save(usuario);
    }

    // LOGIN: compara usuario y contrasena contra lo almacenado en la BD
    @Override
    public boolean autenticar(String username, String password) {
        Optional<Usuario> usuarioEncontrado = usuarioRepository.findByUsername(username);
        if (usuarioEncontrado.isEmpty()) {
            return false;
        }
        Usuario usuario = usuarioEncontrado.get();
        return usuario.getPassword().equals(password);
    }

    @Override
    public boolean existeUsuario(String username) {
        return usuarioRepository.existsByUsername(username);
    }
}