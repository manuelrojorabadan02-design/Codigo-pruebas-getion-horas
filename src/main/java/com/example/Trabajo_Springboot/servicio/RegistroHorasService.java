package com.example.Trabajo_Springboot.servicio;

import com.example.Trabajo_Springboot.dominio.DiaHoras;
import com.example.Trabajo_Springboot.dominio.DiaSemana;
import com.example.Trabajo_Springboot.dominio.EstadoRegistro;
import com.example.Trabajo_Springboot.dominio.RegistroHoras;
import com.example.Trabajo_Springboot.dominio.Usuario;
import com.example.Trabajo_Springboot.dto.RegistroHorasDTO;
import com.example.Trabajo_Springboot.repositorio.RegistroHorasRepository;
import jakarta.persistence.EntityNotFoundException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.List;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RegistroHorasService {

    private static final BigDecimal HORAS_MAXIMAS_DIA = new BigDecimal("24.00");

    private final RegistroHorasRepository registroHorasRepository;
    private final UsuarioService usuarioService;

    public RegistroHorasService(RegistroHorasRepository registroHorasRepository, UsuarioService usuarioService) {
        this.registroHorasRepository = registroHorasRepository;
        this.usuarioService = usuarioService;
    }

    @Transactional
    public RegistroHoras crearRegistroSemanalConDias(RegistroHorasDTO dto, String emailUsuario) {
        Usuario usuario = usuarioService.buscarPorEmail(emailUsuario);
        RegistroHoras registro = new RegistroHoras();
        registro.setUsuario(usuario);
        registro.setEstado(EstadoRegistro.BORRADOR);
        aplicarDto(registro, dto);
        return registroHorasRepository.save(registro);
    }

    @Transactional(readOnly = true)
    public BigDecimal calcularTotalHoras(List<DiaHoras> dias) {
        return dias.stream()
                .map(DiaHoras::getHoras)
                .map(this::normalizarHoras)
                .reduce(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP), BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }

    @Transactional(readOnly = true)
    public List<RegistroHoras> listarRegistrosDelUsuarioAutenticado(String emailUsuario) {
        Usuario usuario = usuarioService.buscarPorEmail(emailUsuario);
        return registroHorasRepository.findByUsuarioId(usuario.getId()).stream()
                .sorted(Comparator.comparing(RegistroHoras::getFechaCreacion).reversed())
                .toList();
    }

    @Transactional(readOnly = true)
    public List<RegistroHoras> listarTodosRegistrosParaAdmin() {
        return registroHorasRepository.findAllByOrderByFechaCreacionDesc();
    }

    @Transactional(readOnly = true)
    public List<RegistroHoras> listarPorEstado(EstadoRegistro estado) {
        return registroHorasRepository.findByEstado(estado);
    }

    @Transactional(readOnly = true)
    public RegistroHoras buscarPorId(Long id) {
        return registroHorasRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Registro de horas no encontrado"));
    }

    @Transactional(readOnly = true)
    public RegistroHoras buscarPropio(Long id, String emailUsuario) {
        RegistroHoras registro = buscarPorId(id);
        validarPropietario(registro, emailUsuario);
        return registro;
    }

    @Transactional(readOnly = true)
    public RegistroHorasDTO convertirADTO(RegistroHoras registro) {
        RegistroHorasDTO dto = new RegistroHorasDTO();
        dto.setId(registro.getId());
        dto.setFechaInicioSemana(registro.getFechaInicioSemana());
        dto.setFechaFinSemana(registro.getFechaFinSemana());
        dto.setDescripcion(registro.getDescripcion());
        registro.getDias().forEach(dto::aplicarDia);
        return dto;
    }

    @Transactional
    public RegistroHoras editarRegistro(Long id, RegistroHorasDTO dto, String emailUsuario) {
        RegistroHoras registro = buscarPorId(id);
        validarPropietario(registro, emailUsuario);
        validarEditablePorUsuario(registro);
        aplicarDto(registro, dto);
        return registroHorasRepository.save(registro);
    }

    @Transactional
    public RegistroHoras editarRegistroAdmin(Long id, RegistroHorasDTO dto) {
        RegistroHoras registro = buscarPorId(id);
        validarEditablePorAdmin(registro);
        aplicarDto(registro, dto);
        return registroHorasRepository.save(registro);
    }

    @Transactional
    public void eliminarRegistro(Long id, String emailUsuario) {
        RegistroHoras registro = buscarPorId(id);
        validarPropietario(registro, emailUsuario);
        if (registro.getEstado() != EstadoRegistro.BORRADOR) {
            throw new IllegalArgumentException("Solo se pueden eliminar registros en borrador");
        }
        registroHorasRepository.delete(registro);
    }

    @Transactional
    public void eliminarRegistroAdmin(Long id) {
        RegistroHoras registro = buscarPorId(id);
        validarEliminablePorAdmin(registro);
        registroHorasRepository.delete(registro);
    }

    @Transactional
    public RegistroHoras enviarRegistro(Long id, String emailUsuario) {
        RegistroHoras registro = buscarPorId(id);
        validarPropietario(registro, emailUsuario);
        if (registro.getEstado() != EstadoRegistro.BORRADOR && registro.getEstado() != EstadoRegistro.RECHAZADO) {
            throw new IllegalArgumentException("Solo puedes enviar registros en borrador o rechazados");
        }
        registro.setEstado(EstadoRegistro.ENVIADO);
        return registroHorasRepository.save(registro);
    }

    @Transactional
    public RegistroHoras aprobarRegistro(Long id) {
        RegistroHoras registro = buscarPorId(id);
        validarRegistroEnviado(registro, "Solo se pueden aprobar registros enviados");
        registro.setEstado(EstadoRegistro.APROBADO);
        return registroHorasRepository.save(registro);
    }

    @Transactional
    public RegistroHoras rechazarRegistro(Long id) {
        RegistroHoras registro = buscarPorId(id);
        validarRegistroEnviado(registro, "Solo se pueden rechazar registros enviados");
        registro.setEstado(EstadoRegistro.RECHAZADO);
        return registroHorasRepository.save(registro);
    }

    private void aplicarDto(RegistroHoras registro, RegistroHorasDTO dto) {
        validarFechas(dto);
        registro.setFechaInicioSemana(dto.getFechaInicioSemana());
        registro.setFechaFinSemana(dto.getFechaFinSemana());
        registro.setDescripcion(dto.getDescripcion());
        registro.getDias().clear();
        for (DiaSemana diaSemana : DiaSemana.values()) {
            DiaHoras diaHoras = new DiaHoras(
                    diaSemana,
                    normalizarHoras(dto.getHorasPorDia(diaSemana)),
                    dto.getTareaPorDia(diaSemana)
            );
            registro.addDia(diaHoras);
        }
        registro.setTotalHoras(calcularTotalHoras(registro.getDias()));
        validarTotalSemanal(registro.getTotalHoras());
    }

    private void validarFechas(RegistroHorasDTO dto) {
        if (dto.getFechaInicioSemana() == null || dto.getFechaFinSemana() == null) {
            throw new IllegalArgumentException("Las fechas de la semana son obligatorias");
        }
        if (dto.getFechaFinSemana().isBefore(dto.getFechaInicioSemana())) {
            throw new IllegalArgumentException("La fecha de fin no puede ser anterior a la fecha de inicio");
        }
    }

    private BigDecimal normalizarHoras(BigDecimal horas) {
        BigDecimal valor = horas == null ? BigDecimal.ZERO : horas;
        if (valor.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Las horas no pueden ser negativas");
        }
        if (valor.compareTo(HORAS_MAXIMAS_DIA) > 0) {
            throw new IllegalArgumentException("Las horas de un dia no pueden superar 24");
        }
        return valor.setScale(2, RoundingMode.HALF_UP);
    }

    private void validarTotalSemanal(BigDecimal totalHoras) {
        if (totalHoras != null && totalHoras.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("El total semanal no puede ser negativo");
        }
    }

    private void validarEditablePorUsuario(RegistroHoras registro) {
        if (registro.getEstado() != EstadoRegistro.BORRADOR && registro.getEstado() != EstadoRegistro.RECHAZADO) {
            throw new IllegalArgumentException("Solo se pueden editar registros en borrador o rechazados");
        }
    }

    private void validarEditablePorAdmin(RegistroHoras registro) {
        if (registro.getEstado() == EstadoRegistro.APROBADO) {
            throw new IllegalArgumentException("No se pueden editar registros aprobados");
        }
    }

    private void validarEliminablePorAdmin(RegistroHoras registro) {
        if (registro.getEstado() == EstadoRegistro.APROBADO) {
            throw new IllegalArgumentException("No se pueden eliminar registros aprobados");
        }
    }

    private void validarRegistroEnviado(RegistroHoras registro, String mensaje) {
        if (registro.getEstado() != EstadoRegistro.ENVIADO) {
            throw new IllegalArgumentException(mensaje);
        }
    }

    private void validarPropietario(RegistroHoras registro, String emailUsuario) {
        if (!registro.getUsuario().getEmail().equalsIgnoreCase(emailUsuario)) {
            throw new AccessDeniedException("No puedes acceder a un registro de otro usuario");
        }
    }
}
