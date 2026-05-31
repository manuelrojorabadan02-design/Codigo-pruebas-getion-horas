package com.example.Trabajo_Springboot.servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.Trabajo_Springboot.dominio.Rol;
import com.example.Trabajo_Springboot.dominio.Usuario;
import com.example.Trabajo_Springboot.dto.UsuarioDTO;
import com.example.Trabajo_Springboot.repositorio.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Test
    void crearUsuarioConEmailNuevoGuardaUsuario() {
        UsuarioService usuarioService = new UsuarioService(usuarioRepository, passwordEncoder);
        UsuarioDTO dto = usuarioDto("Juan", "Perez", "Juan.Perez@Empresa.com", "1234", Rol.USUARIO);
        Usuario actor = actorSuperadmin();

        when(usuarioRepository.existsByEmail("juan.perez@empresa.com")).thenReturn(false);
        when(passwordEncoder.encode("1234")).thenReturn("password-cifrada");
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Usuario resultado = usuarioService.crearUsuario(dto, actor);

        assertEquals("juan.perez@empresa.com", resultado.getEmail());
        assertEquals("password-cifrada", resultado.getPassword());
        assertEquals(Rol.USUARIO, resultado.getRol());
        assertTrue(resultado.getActivo());
        verify(usuarioRepository).save(any(Usuario.class));
    }

    @Test
    void crearUsuarioConEmailDuplicadoLanzaExcepcion() {
        UsuarioService usuarioService = new UsuarioService(usuarioRepository, passwordEncoder);
        UsuarioDTO dto = usuarioDto("Juan", "Perez", "juan.perez@empresa.com", "1234", Rol.USUARIO);

        when(usuarioRepository.existsByEmail("juan.perez@empresa.com")).thenReturn(true);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> usuarioService.crearUsuario(dto, actorSuperadmin()));

        assertEquals("Ya existe un usuario con ese email", ex.getMessage());
        verify(passwordEncoder, never()).encode(any());
        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void crearUsuarioCifraPasswordConBCrypt() {
        BCryptPasswordEncoder bcrypt = new BCryptPasswordEncoder();
        UsuarioService usuarioService = new UsuarioService(usuarioRepository, bcrypt);
        UsuarioDTO dto = usuarioDto("Ana", "Lopez", "ana.lopez@empresa.com", "1234", Rol.USUARIO);

        when(usuarioRepository.existsByEmail("ana.lopez@empresa.com")).thenReturn(false);
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Usuario resultado = usuarioService.crearUsuario(dto, actorSuperadmin());

        assertNotEquals("1234", resultado.getPassword());
        assertTrue(resultado.getPassword().startsWith("$2"));
        assertTrue(bcrypt.matches("1234", resultado.getPassword()));
    }

    private UsuarioDTO usuarioDto(String nombre, String apellidos, String email, String password, Rol rol) {
        UsuarioDTO dto = new UsuarioDTO();
        dto.setNombre(nombre);
        dto.setApellidos(apellidos);
        dto.setEmail(email);
        dto.setPasswordTemporal(password);
        dto.setRol(rol);
        dto.setActivo(true);
        dto.setDebeCambiarPassword(true);
        return dto;
    }

    private Usuario actorSuperadmin() {
        Usuario actor = new Usuario();
        actor.setId(1L);
        actor.setEmail("superadmin@gmail.com");
        actor.setRol(Rol.SUPERADMIN);
        actor.setActivo(true);
        return actor;
    }
}
