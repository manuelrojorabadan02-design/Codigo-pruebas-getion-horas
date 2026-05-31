package com.example.Trabajo_Springboot.servicio;

import com.example.Trabajo_Springboot.dominio.DiaHoras;
import com.example.Trabajo_Springboot.repositorio.DiaHorasRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DiaHorasService {

    private final DiaHorasRepository diaHorasRepository;

    public DiaHorasService(DiaHorasRepository diaHorasRepository) {
        this.diaHorasRepository = diaHorasRepository;
    }

    @Transactional(readOnly = true)
    public List<DiaHoras> listarPorRegistro(Long registroHorasId) {
        return diaHorasRepository.findByRegistroHorasIdOrderByIdAsc(registroHorasId);
    }

    @Transactional
    public DiaHoras guardar(DiaHoras diaHoras) {
        return diaHorasRepository.save(diaHoras);
    }

    @Transactional
    public void eliminar(DiaHoras diaHoras) {
        diaHorasRepository.delete(diaHoras);
    }
}
