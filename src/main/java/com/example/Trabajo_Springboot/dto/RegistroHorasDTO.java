package com.example.Trabajo_Springboot.dto;

import com.example.Trabajo_Springboot.dominio.DiaHoras;
import com.example.Trabajo_Springboot.dominio.DiaSemana;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;

public class RegistroHorasDTO {

    private Long id;

    @NotNull(message = "La fecha de inicio es obligatoria")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate fechaInicioSemana;

    @NotNull(message = "La fecha de fin es obligatoria")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate fechaFinSemana;

    @Size(max = 1000, message = "La descripcion no puede superar 1000 caracteres")
    private String descripcion;

    @DecimalMin(value = "0.00", message = "Las horas no pueden ser negativas")
    @DecimalMax(value = "24.00", message = "Las horas de un dia no pueden superar 24")
    private BigDecimal horasLunes = BigDecimal.ZERO;
    private String tareaLunes;

    @DecimalMin(value = "0.00", message = "Las horas no pueden ser negativas")
    @DecimalMax(value = "24.00", message = "Las horas de un dia no pueden superar 24")
    private BigDecimal horasMartes = BigDecimal.ZERO;
    private String tareaMartes;

    @DecimalMin(value = "0.00", message = "Las horas no pueden ser negativas")
    @DecimalMax(value = "24.00", message = "Las horas de un dia no pueden superar 24")
    private BigDecimal horasMiercoles = BigDecimal.ZERO;
    private String tareaMiercoles;

    @DecimalMin(value = "0.00", message = "Las horas no pueden ser negativas")
    @DecimalMax(value = "24.00", message = "Las horas de un dia no pueden superar 24")
    private BigDecimal horasJueves = BigDecimal.ZERO;
    private String tareaJueves;

    @DecimalMin(value = "0.00", message = "Las horas no pueden ser negativas")
    @DecimalMax(value = "24.00", message = "Las horas de un dia no pueden superar 24")
    private BigDecimal horasViernes = BigDecimal.ZERO;
    private String tareaViernes;

    @DecimalMin(value = "0.00", message = "Las horas no pueden ser negativas")
    @DecimalMax(value = "24.00", message = "Las horas de un dia no pueden superar 24")
    private BigDecimal horasSabado = BigDecimal.ZERO;
    private String tareaSabado;

    @DecimalMin(value = "0.00", message = "Las horas no pueden ser negativas")
    @DecimalMax(value = "24.00", message = "Las horas de un dia no pueden superar 24")
    private BigDecimal horasDomingo = BigDecimal.ZERO;
    private String tareaDomingo;

    public BigDecimal getHorasPorDia(DiaSemana diaSemana) {
        return switch (diaSemana) {
            case LUNES -> horasLunes;
            case MARTES -> horasMartes;
            case MIERCOLES -> horasMiercoles;
            case JUEVES -> horasJueves;
            case VIERNES -> horasViernes;
            case SABADO -> horasSabado;
            case DOMINGO -> horasDomingo;
        };
    }

    public String getTareaPorDia(DiaSemana diaSemana) {
        return switch (diaSemana) {
            case LUNES -> tareaLunes;
            case MARTES -> tareaMartes;
            case MIERCOLES -> tareaMiercoles;
            case JUEVES -> tareaJueves;
            case VIERNES -> tareaViernes;
            case SABADO -> tareaSabado;
            case DOMINGO -> tareaDomingo;
        };
    }

    public void aplicarDia(DiaHoras diaHoras) {
        if (diaHoras == null || diaHoras.getDiaSemana() == null) {
            return;
        }
        switch (diaHoras.getDiaSemana()) {
            case LUNES -> {
                horasLunes = diaHoras.getHoras();
                tareaLunes = diaHoras.getTareaRealizada();
            }
            case MARTES -> {
                horasMartes = diaHoras.getHoras();
                tareaMartes = diaHoras.getTareaRealizada();
            }
            case MIERCOLES -> {
                horasMiercoles = diaHoras.getHoras();
                tareaMiercoles = diaHoras.getTareaRealizada();
            }
            case JUEVES -> {
                horasJueves = diaHoras.getHoras();
                tareaJueves = diaHoras.getTareaRealizada();
            }
            case VIERNES -> {
                horasViernes = diaHoras.getHoras();
                tareaViernes = diaHoras.getTareaRealizada();
            }
            case SABADO -> {
                horasSabado = diaHoras.getHoras();
                tareaSabado = diaHoras.getTareaRealizada();
            }
            case DOMINGO -> {
                horasDomingo = diaHoras.getHoras();
                tareaDomingo = diaHoras.getTareaRealizada();
            }
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDate getFechaInicioSemana() {
        return fechaInicioSemana;
    }

    public void setFechaInicioSemana(LocalDate fechaInicioSemana) {
        this.fechaInicioSemana = fechaInicioSemana;
    }

    public LocalDate getFechaFinSemana() {
        return fechaFinSemana;
    }

    public void setFechaFinSemana(LocalDate fechaFinSemana) {
        this.fechaFinSemana = fechaFinSemana;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public BigDecimal getHorasLunes() {
        return horasLunes;
    }

    public void setHorasLunes(BigDecimal horasLunes) {
        this.horasLunes = horasLunes;
    }

    public String getTareaLunes() {
        return tareaLunes;
    }

    public void setTareaLunes(String tareaLunes) {
        this.tareaLunes = tareaLunes;
    }

    public BigDecimal getHorasMartes() {
        return horasMartes;
    }

    public void setHorasMartes(BigDecimal horasMartes) {
        this.horasMartes = horasMartes;
    }

    public String getTareaMartes() {
        return tareaMartes;
    }

    public void setTareaMartes(String tareaMartes) {
        this.tareaMartes = tareaMartes;
    }

    public BigDecimal getHorasMiercoles() {
        return horasMiercoles;
    }

    public void setHorasMiercoles(BigDecimal horasMiercoles) {
        this.horasMiercoles = horasMiercoles;
    }

    public String getTareaMiercoles() {
        return tareaMiercoles;
    }

    public void setTareaMiercoles(String tareaMiercoles) {
        this.tareaMiercoles = tareaMiercoles;
    }

    public BigDecimal getHorasJueves() {
        return horasJueves;
    }

    public void setHorasJueves(BigDecimal horasJueves) {
        this.horasJueves = horasJueves;
    }

    public String getTareaJueves() {
        return tareaJueves;
    }

    public void setTareaJueves(String tareaJueves) {
        this.tareaJueves = tareaJueves;
    }

    public BigDecimal getHorasViernes() {
        return horasViernes;
    }

    public void setHorasViernes(BigDecimal horasViernes) {
        this.horasViernes = horasViernes;
    }

    public String getTareaViernes() {
        return tareaViernes;
    }

    public void setTareaViernes(String tareaViernes) {
        this.tareaViernes = tareaViernes;
    }

    public BigDecimal getHorasSabado() {
        return horasSabado;
    }

    public void setHorasSabado(BigDecimal horasSabado) {
        this.horasSabado = horasSabado;
    }

    public String getTareaSabado() {
        return tareaSabado;
    }

    public void setTareaSabado(String tareaSabado) {
        this.tareaSabado = tareaSabado;
    }

    public BigDecimal getHorasDomingo() {
        return horasDomingo;
    }

    public void setHorasDomingo(BigDecimal horasDomingo) {
        this.horasDomingo = horasDomingo;
    }

    public String getTareaDomingo() {
        return tareaDomingo;
    }

    public void setTareaDomingo(String tareaDomingo) {
        this.tareaDomingo = tareaDomingo;
    }
}
