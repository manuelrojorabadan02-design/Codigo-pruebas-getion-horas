package com.example.Trabajo_Springboot.servicio;

import com.example.Trabajo_Springboot.dominio.Rol;
import com.example.Trabajo_Springboot.dominio.Usuario;
import com.example.Trabajo_Springboot.dto.UsuarioDTO;
import com.example.Trabajo_Springboot.repositorio.UsuarioRepository;
import jakarta.persistence.EntityNotFoundException;
import java.util.Arrays;
import java.util.List;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public Usuario crearUsuario(UsuarioDTO usuarioDTO, Usuario actor) {
        validarPermisoCrear(usuarioDTO.getRol(), actor);
        if (!StringUtils.hasText(usuarioDTO.getPasswordTemporal())) {
            throw new IllegalArgumentException("La contraseña temporal es obligatoria");
        }
        String emailNormalizado = usuarioDTO.getEmail().trim().toLowerCase();
        if (usuarioRepository.existsByEmail(emailNormalizado)) {
            throw new IllegalArgumentException("Ya existe un usuario con ese email");
        }

        Usuario usuario = new Usuario();
        usuario.setNombre(usuarioDTO.getNombre());
        usuario.setApellidos(usuarioDTO.getApellidos());
        usuario.setEmail(emailNormalizado);
        usuario.setPassword(passwordEncoder.encode(usuarioDTO.getPasswordTemporal()));
        usuario.setRol(usuarioDTO.getRol());
        usuario.setActivo(Boolean.TRUE.equals(usuarioDTO.getActivo()));
        usuario.setDebeCambiarPassword(Boolean.TRUE.equals(usuarioDTO.getDebeCambiarPassword()));
        return usuarioRepository.save(usuario);
    }

    @Transactional
    public Usuario crearUsuarioInicial(String nombre, String apellidos, String email, String password,
                                       Rol rol, boolean activo, boolean debeCambiarPassword) {
        Usuario usuario = new Usuario();
        usuario.setNombre(nombre);
        usuario.setApellidos(apellidos);
        usuario.setEmail(email.trim().toLowerCase());
        usuario.setPassword(passwordEncoder.encode(password));
        usuario.setRol(rol);
        usuario.setActivo(activo);
        usuario.setDebeCambiarPassword(debeCambiarPassword);
        return usuarioRepository.save(usuario);
    }

    @Transactional(readOnly = true)
    public List<Usuario> listarUsuarios() {
        return usuarioRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Usuario buscarPorId(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Usuario no encontrado"));
    }

    @Transactional(readOnly = true)
    public Usuario buscarPorEmail(String email) {
        return usuarioRepository.findByEmail(email.trim().toLowerCase())
                .orElseThrow(() -> new EntityNotFoundException("Usuario no encontrado"));
    }

    @Transactional
    public Usuario editarUsuario(Long id, UsuarioDTO usuarioDTO, Usuario actor) {
        Usuario usuario = buscarPorId(id);
        validarPermisoGestion(usuario, actor);
        validarPermisoCrear(usuarioDTO.getRol(), actor);

        String emailNuevo = usuarioDTO.getEmail().trim().toLowerCase();
        if (actor != null && actor.getId().equals(usuario.getId()) && !usuario.getEmail().equalsIgnoreCase(emailNuevo)) {
            throw new IllegalArgumentException("No puedes cambiar el email de la sesion actual");
        }
        if (actor != null && actor.getId().equals(usuario.getId()) && !Boolean.TRUE.equals(usuarioDTO.getActivo())) {
            throw new IllegalArgumentException("No puedes desactivar la sesion actual");
        }
        if (actor != null && actor.getId().equals(usuario.getId()) && usuarioDTO.getRol() != usuario.getRol()) {
            throw new IllegalArgumentException("No puedes cambiar el rol de la sesion actual");
        }
        if (!usuario.getEmail().equalsIgnoreCase(emailNuevo) && usuarioRepository.existsByEmail(emailNuevo)) {
            throw new IllegalArgumentException("Ya existe un usuario con ese email");
        }

        usuario.setNombre(usuarioDTO.getNombre());
        usuario.setApellidos(usuarioDTO.getApellidos());
        usuario.setEmail(emailNuevo);
        usuario.setRol(usuarioDTO.getRol());
        usuario.setActivo(Boolean.TRUE.equals(usuarioDTO.getActivo()));
        usuario.setDebeCambiarPassword(Boolean.TRUE.equals(usuarioDTO.getDebeCambiarPassword()));
        if (StringUtils.hasText(usuarioDTO.getPasswordTemporal())) {
            usuario.setPassword(passwordEncoder.encode(usuarioDTO.getPasswordTemporal()));
        }
        return usuarioRepository.save(usuario);
    }

    @Transactional
    public void desactivarUsuario(Long id, Usuario actor) {
        Usuario usuario = buscarPorId(id);
        validarPermisoGestion(usuario, actor);
        if (actor != null && actor.getId().equals(usuario.getId())) {
            throw new IllegalArgumentException("No puedes desactivar tu propio usuario");
        }
        usuario.setActivo(false);
        usuarioRepository.save(usuario);
    }

    @Transactional
    public void cambiarPassword(String email, String nuevaPassword) {
        if (!StringUtils.hasText(nuevaPassword) || nuevaPassword.length() < 4) {
            throw new IllegalArgumentException("La nueva contraseña debe tener al menos 4 caracteres");
        }
        Usuario usuario = buscarPorEmail(email);
        usuario.setPassword(passwordEncoder.encode(nuevaPassword));
        usuario.setDebeCambiarPassword(false);
        usuarioRepository.save(usuario);
    }

    @Transactional(readOnly = true)
    public boolean debeCambiarPassword(String email) {
        return Boolean.TRUE.equals(buscarPorEmail(email).getDebeCambiarPassword());
    }

    @Transactional(readOnly = true)
    public UsuarioDTO convertirADTO(Usuario usuario) {
        UsuarioDTO dto = new UsuarioDTO();
        dto.setId(usuario.getId());
        dto.setNombre(usuario.getNombre());
        dto.setApellidos(usuario.getApellidos());
        dto.setEmail(usuario.getEmail());
        dto.setRol(usuario.getRol());
        dto.setActivo(usuario.getActivo());
        dto.setDebeCambiarPassword(usuario.getDebeCambiarPassword());
        return dto;
    }

    public List<Rol> rolesPermitidosPara(Usuario actor) {
        if (actor != null && actor.getRol() == Rol.SUPERADMIN) {
            return Arrays.asList(Rol.values());
        }
        return List.of(Rol.USUARIO);
    }

    public boolean puedeGestionarUsuario(Usuario objetivo, Usuario actor) {
        if (actor == null) {
            return false;
        }
        if (actor.getRol() == Rol.SUPERADMIN) {
            return true;
        }
        return actor.getRol() == Rol.ADMIN && objetivo.getRol() == Rol.USUARIO;
    }

    private void validarPermisoCrear(Rol rol, Usuario actor) {
        if (actor == null) {
            throw new AccessDeniedException("No autorizado");
        }
        if (actor.getRol() == Rol.SUPERADMIN) {
            return;
        }
        if (actor.getRol() == Rol.ADMIN && rol == Rol.USUARIO) {
            return;
        }
        throw new AccessDeniedException("No puedes asignar ese rol");
    }

    private void validarPermisoGestion(Usuario objetivo, Usuario actor) {
        if (!puedeGestionarUsuario(objetivo, actor)) {
            throw new AccessDeniedException("No puedes modificar este usuario");
        }
    }
}
