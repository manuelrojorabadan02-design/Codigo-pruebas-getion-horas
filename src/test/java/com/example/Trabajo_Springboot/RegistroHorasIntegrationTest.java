package com.example.Trabajo_Springboot;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.Trabajo_Springboot.dominio.EstadoRegistro;
import com.example.Trabajo_Springboot.dominio.RegistroHoras;
import com.example.Trabajo_Springboot.dominio.Rol;
import com.example.Trabajo_Springboot.dominio.Usuario;
import com.example.Trabajo_Springboot.repositorio.RegistroHorasRepository;
import com.example.Trabajo_Springboot.repositorio.UsuarioRepository;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class RegistroHorasIntegrationTest {

    private static final String EMAIL_USUARIO = "integracion@empresa.com";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private RegistroHorasRepository registroHorasRepository;

    private Usuario usuario;

    @BeforeEach
    void setUp() {
        registroHorasRepository.deleteAll();
        usuarioRepository.deleteAll();

        Usuario nuevoUsuario = new Usuario();
        nuevoUsuario.setNombre("Usuario");
        nuevoUsuario.setApellidos("Integracion");
        nuevoUsuario.setEmail(EMAIL_USUARIO);
        nuevoUsuario.setPassword("{noop}1234");
        nuevoUsuario.setRol(Rol.USUARIO);
        nuevoUsuario.setActivo(true);
        nuevoUsuario.setDebeCambiarPassword(false);
        usuario = usuarioRepository.save(nuevoUsuario);
    }

    @Test
    @WithMockUser(username = EMAIL_USUARIO, roles = "USUARIO")
    void crearRegistroDesdeRutaRealGuardaTotalCorrecto() throws Exception {
        mockMvc.perform(post("/mis-horas")
                        .with(csrf())
                        .param("fechaInicioSemana", "2026-05-04")
                        .param("fechaFinSemana", "2026-05-10")
                        .param("descripcion", "Semana de prueba de integracion")
                        .param("horasLunes", "4")
                        .param("horasMartes", "5")
                        .param("horasMiercoles", "3")
                        .param("horasJueves", "6")
                        .param("horasViernes", "2")
                        .param("horasSabado", "0")
                        .param("horasDomingo", "0"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/mis-horas"));

        List<RegistroHoras> registros = registroHorasRepository.findByUsuarioId(usuario.getId());

        assertThat(registros).hasSize(1);
        assertThat(registros.get(0).getTotalHoras()).isEqualByComparingTo(new BigDecimal("20.00"));
        assertThat(registros.get(0).getEstado()).isEqualTo(EstadoRegistro.BORRADOR);
        assertThat(registros.get(0).getDias()).hasSize(7);
    }
}
