package com.proyecto1.prueba.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.proyecto1.prueba.model.Usuario;
import com.proyecto1.prueba.repository.UsuarioRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/** Pruebas unitarias del servicio de autenticación (verifican la corrección de D01). */
@ExtendWith(MockitoExtension.class)
class AuthServicesImplTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Spy
    private PasswordEncoder passwordEncoder = new BCryptPasswordEncoder(4);

    @InjectMocks
    private AuthServicesImpl authServices;

    private Usuario usuario(String username, String password) {
        Usuario u = new Usuario();
        u.setUsername(username);
        u.setPassword(password);
        return u;
    }

    @Test
    void registrarGuardaLaContrasenaCifrada() {
        when(usuarioRepository.saveAndFlush(any(Usuario.class))).thenAnswer(i -> i.getArgument(0));

        Usuario guardado = authServices.registrar(usuario("admin", "clave123"));

        assertNotEquals("clave123", guardado.getPassword());
        assertTrue(guardado.getPassword().startsWith("$2"));
        assertTrue(passwordEncoder.matches("clave123", guardado.getPassword()));
    }

    @Test
    void autenticarConContrasenaCorrecta() {
        String hash = passwordEncoder.encode("clave123");
        when(usuarioRepository.findByUsername("admin")).thenReturn(Optional.of(usuario("admin", hash)));

        assertTrue(authServices.autenticar("admin", "clave123"));
    }

    @Test
    void autenticarConContrasenaIncorrecta() {
        String hash = passwordEncoder.encode("clave123");
        when(usuarioRepository.findByUsername("admin")).thenReturn(Optional.of(usuario("admin", hash)));

        assertFalse(authServices.autenticar("admin", "otra"));
    }

    @Test
    void autenticarUsuarioInexistente() {
        when(usuarioRepository.findByUsername("nadie")).thenReturn(Optional.empty());

        assertFalse(authServices.autenticar("nadie", "clave123"));
    }

    @Test
    void contrasenaAntiguaEnTextoPlanoSeMigraAlIniciarSesion() {
        Usuario antiguo = usuario("viejo", "clave123");
        when(usuarioRepository.findByUsername("viejo")).thenReturn(Optional.of(antiguo));

        assertTrue(authServices.autenticar("viejo", "clave123"));
        assertTrue(antiguo.getPassword().startsWith("$2"));
        verify(usuarioRepository).save(antiguo);
    }
}
