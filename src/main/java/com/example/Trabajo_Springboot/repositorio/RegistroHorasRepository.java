package com.example.Trabajo_Springboot.repositorio;

import com.example.Trabajo_Springboot.dominio.EstadoRegistro;
import com.example.Trabajo_Springboot.dominio.RegistroHoras;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RegistroHorasRepository extends JpaRepository<RegistroHoras, Long> {

    @EntityGraph(attributePaths = {"usuario", "dias"})
    List<RegistroHoras> findByUsuarioId(Long usuarioId);

    @EntityGraph(attributePaths = {"usuario", "dias"})
    List<RegistroHoras> findByEstado(EstadoRegistro estado);

    @EntityGraph(attributePaths = {"usuario", "dias"})
    List<RegistroHoras> findAllByOrderByFechaCreacionDesc();

    @Override
    @EntityGraph(attributePaths = {"usuario", "dias"})
    Optional<RegistroHoras> findById(Long id);
}
