package com.example.Trabajo_Springboot.repositorio;

import com.example.Trabajo_Springboot.dominio.DiaHoras;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DiaHorasRepository extends JpaRepository<DiaHoras, Long> {

    List<DiaHoras> findByRegistroHorasIdOrderByIdAsc(Long registroHorasId);
}
