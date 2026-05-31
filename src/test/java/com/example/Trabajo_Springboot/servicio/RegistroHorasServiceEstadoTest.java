package com.example.Trabajo_Springboot.servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.example.Trabajo_Springboot.dominio.EstadoRegistro;
import com.example.Trabajo_Springboot.dominio.RegistroHoras;
import com.example.Trabajo_Springboot.dominio.Rol;
import com.example.Trabajo_Springboot.dominio.Usuario;
import com.example.Trabajo_Springboot.repositorio.RegistroHorasRepository;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RegistroHorasServiceEstadoTest {

    @Mock
    private RegistroHorasRepository registroHorasRepository;

    @Mock
    private UsuarioService usuarioService;

    private RegistroHorasService registroHorasService;

    @BeforeEach
    void setUp() {
        registroHorasService = new RegistroHorasService(registroHorasRepository, usuarioService);
        when(registroHorasRepository.save(any(RegistroHoras.class))).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void enviarRegistroCambiaEstadoDeBorradorAEnviado() {
        RegistroHoras registro = registroConEstado(EstadoRegistro.BORRADOR);
        when(registroHorasRepository.findById(1L)).thenReturn(Optional.of(registro));

        RegistroHoras resultado = registroHorasService.enviarRegistro(1L, "usuario@empresa.com");

        assertEquals(EstadoRegistro.ENVIADO, resultado.getEstado());
    }

    @Test
    void aprobarRegistroCambiaEstadoDeEnviadoAAprobado() {
        RegistroHoras registro = registroConEstado(EstadoRegistro.ENVIADO);
        when(registroHorasRepository.findById(1L)).thenReturn(Optional.of(registro));

        RegistroHoras resultado = registroHorasService.aprobarRegistro(1L);

        assertEquals(EstadoRegistro.APROBADO, resultado.getEstado());
    }

    @Test
    void rechazarRegistroCambiaEstadoDeEnviadoARechazado() {
        RegistroHoras registro = registroConEstado(EstadoRegistro.ENVIADO);
        when(registroHorasRepository.findById(1L)).thenReturn(Optional.of(registro));

        RegistroHoras resultado = registroHorasService.rechazarRegistro(1L);

        assertEquals(EstadoRegistro.RECHAZADO, resultado.getEstado());
    }

    private RegistroHoras registroConEstado(EstadoRegistro estado) {
        Usuario usuario = new Usuario();
        usuario.setId(10L);
        usuario.setEmail("usuario@empresa.com");
        usuario.setRol(Rol.USUARIO);

        RegistroHoras registro = new RegistroHoras();
        registro.setId(1L);
        registro.setUsuario(usuario);
        registro.setEstado(estado);
        return registro;
    }
}
