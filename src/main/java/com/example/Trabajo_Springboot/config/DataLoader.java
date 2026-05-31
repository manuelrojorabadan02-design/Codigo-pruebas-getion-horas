package com.example.Trabajo_Springboot.config;

import com.example.Trabajo_Springboot.dominio.Rol;
import com.example.Trabajo_Springboot.repositorio.UsuarioRepository;
import com.example.Trabajo_Springboot.servicio.UsuarioService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataLoader implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final UsuarioService usuarioService;

    public DataLoader(UsuarioRepository usuarioRepository, UsuarioService usuarioService) {
        this.usuarioRepository = usuarioRepository;
        this.usuarioService = usuarioService;
    }

    @Override
    public void run(String... args) {
        if (!usuarioRepository.existsByEmail("superadmin@gmail.com")) {
            usuarioService.crearUsuarioInicial(
                    "SuperAdmin",
                    "Sistema",
                    "superadmin@gmail.com",
                    "1234",
                    Rol.SUPERADMIN,
                    true,
                    false
            );
        }

        if (!usuarioRepository.existsByEmail("usuario@gmail.com")) {
            usuarioService.crearUsuarioInicial(
                    "Usuario",
                    "Prueba",
                    "usuario@gmail.com",
                    "1234",
                    Rol.USUARIO,
                    true,
                    true
            );
        }
    }
}
