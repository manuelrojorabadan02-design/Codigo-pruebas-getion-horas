package com.example.Trabajo_Springboot.servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.example.Trabajo_Springboot.dominio.DiaHoras;
import com.example.Trabajo_Springboot.dominio.DiaSemana;
import com.example.Trabajo_Springboot.repositorio.RegistroHorasRepository;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RegistroHorasServiceTest {

    @Mock
    private RegistroHorasRepository registroHorasRepository;

    @Mock
    private UsuarioService usuarioService;

    private RegistroHorasService registroHorasService;

    @BeforeEach
    void setUp() {
        registroHorasService = new RegistroHorasService(registroHorasRepository, usuarioService);
    }

    @Test
    void calcularTotalHorasSumaLosDiasDeLaSemana() {
        List<DiaHoras> dias = List.of(
                dia(DiaSemana.LUNES, "4"),
                dia(DiaSemana.MARTES, "5"),
                dia(DiaSemana.MIERCOLES, "3"),
                dia(DiaSemana.JUEVES, "6"),
                dia(DiaSemana.VIERNES, "2"),
                dia(DiaSemana.SABADO, "0"),
                dia(DiaSemana.DOMINGO, "0")
        );

        BigDecimal total = registroHorasService.calcularTotalHoras(dias);

        assertEquals(new BigDecimal("20.00"), total);
    }

    @Test
    void calcularTotalHorasNoPermiteHorasNegativas() {
        List<DiaHoras> dias = List.of(dia(DiaSemana.LUNES, "-3"));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> registroHorasService.calcularTotalHoras(dias));

        assertEquals("Las horas no pueden ser negativas", ex.getMessage());
    }

    @Test
    void calcularTotalHorasNoPermiteMasDeVeinticuatroHorasEnUnDia() {
        List<DiaHoras> dias = List.of(dia(DiaSemana.LUNES, "25"));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> registroHorasService.calcularTotalHoras(dias));

        assertEquals("Las horas de un dia no pueden superar 24", ex.getMessage());
    }

    private DiaHoras dia(DiaSemana diaSemana, String horas) {
        return new DiaHoras(diaSemana, new BigDecimal(horas), "Tarea " + diaSemana.name());
    }
}
