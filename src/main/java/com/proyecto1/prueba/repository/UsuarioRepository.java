package com.proyecto1.prueba.repository;

import com.proyecto1.prueba.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    // Busca un usuario por su nombre de usuario (usado en el login)
    Optional<Usuario> findByUsername(String username);

    // Verifica si ya existe un usuario con ese username (evita duplicados)
    boolean existsByUsername(String username);
}