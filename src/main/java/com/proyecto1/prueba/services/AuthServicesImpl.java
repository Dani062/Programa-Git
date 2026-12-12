package com.proyecto1.prueba.services;

import com.proyecto1.prueba.model.Usuario;
import com.proyecto1.prueba.repository.UsuarioRepository;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthServicesImpl implements AuthServices {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // REGISTRO: guarda el usuario con la contraseña cifrada con BCrypt (corrige D01).
    // saveAndFlush hace que un usuario duplicado falle aquí mismo por la
    // restricción UNIQUE de la base de datos (corrige D06).
    @Override
    public Usuario registrar(Usuario usuario) {
        usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));
        return usuarioRepository.saveAndFlush(usuario);
    }

    // LOGIN: compara la contraseña recibida con el hash guardado.
    @Override
    public boolean autenticar(String username, String password) {
        Optional<Usuario> usuarioEncontrado = usuarioRepository.findByUsername(username);
        if (usuarioEncontrado.isEmpty()) {
            return false;
        }
        Usuario usuario = usuarioEncontrado.get();
        String guardada = usuario.getPassword();

        if (esHashBCrypt(guardada)) {
            return passwordEncoder.matches(password, guardada);
        }

        // Migración: usuarios creados antes de esta versión tienen la contraseña
        // en texto plano. Si coincide, se cifra en ese momento y se guarda.
        if (guardada != null && guardada.equals(password)) {
            usuario.setPassword(passwordEncoder.encode(password));
            usuarioRepository.save(usuario);
            return true;
        }
        return false;
    }

    @Override
    public boolean existeUsuario(String username) {
        return usuarioRepository.existsByUsername(username);
    }

    private boolean esHashBCrypt(String valor) {
        return valor != null && valor.length() == 60
                && (valor.startsWith("$2a$") || valor.startsWith("$2b$") || valor.startsWith("$2y$"));
    }
}
