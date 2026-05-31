package com.example.Trabajo_Springboot.dominio;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;

@Entity
@Table(name = "dia_horas")
public class DiaHoras {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private DiaSemana diaSemana;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal horas = BigDecimal.ZERO;

    @Column(length = 500)
    private String tareaRealizada;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "registro_horas_id", nullable = false)
    private RegistroHoras registroHoras;

    public DiaHoras() {
    }

    public DiaHoras(DiaSemana diaSemana, BigDecimal horas, String tareaRealizada) {
        this.diaSemana = diaSemana;
        this.horas = horas;
        this.tareaRealizada = tareaRealizada;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public DiaSemana getDiaSemana() {
        return diaSemana;
    }

    public void setDiaSemana(DiaSemana diaSemana) {
        this.diaSemana = diaSemana;
    }

    public BigDecimal getHoras() {
        return horas;
    }

    public void setHoras(BigDecimal horas) {
        this.horas = horas;
    }

    public String getTareaRealizada() {
        return tareaRealizada;
    }

    public void setTareaRealizada(String tareaRealizada) {
        this.tareaRealizada = tareaRealizada;
    }

    public RegistroHoras getRegistroHoras() {
        return registroHoras;
    }

    public void setRegistroHoras(RegistroHoras registroHoras) {
        this.registroHoras = registroHoras;
    }
}
