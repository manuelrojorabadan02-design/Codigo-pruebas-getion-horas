package com.example.Trabajo_Springboot.controlador;

import com.example.Trabajo_Springboot.dominio.Usuario;
import com.example.Trabajo_Springboot.dto.UsuarioDTO;
import com.example.Trabajo_Springboot.servicio.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@PreAuthorize("hasAnyRole('ADMIN','SUPERADMIN')")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping("/usuarios")
    public String listarUsuarios(Model model, Authentication authentication) {
        Usuario actor = obtenerActor(authentication);
        model.addAttribute("usuarios", usuarioService.listarUsuarios());
        model.addAttribute("usuarioActual", actor);
        return "usuarios/lista";
    }

    @GetMapping("/usuarios/nuevo")
    public String nuevoUsuario(Model model, Authentication authentication) {
        UsuarioDTO usuarioDTO = new UsuarioDTO();
        usuarioDTO.setActivo(true);
        usuarioDTO.setDebeCambiarPassword(true);
        prepararFormulario(model, usuarioDTO, authentication, false);
        return "usuarios/form";
    }

    @PostMapping("/usuarios")
    public String crearUsuario(@Valid @ModelAttribute("usuarioDTO") UsuarioDTO usuarioDTO,
                               BindingResult bindingResult,
                               Authentication authentication,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            prepararFormulario(model, usuarioDTO, authentication, false);
            return "usuarios/form";
        }

        try {
            usuarioService.crearUsuario(usuarioDTO, obtenerActor(authentication));
            redirectAttributes.addFlashAttribute("exito", "Usuario creado correctamente");
            return "redirect:/usuarios";
        } catch (IllegalArgumentException | AccessDeniedException ex) {
            model.addAttribute("error", ex.getMessage());
            prepararFormulario(model, usuarioDTO, authentication, false);
            return "usuarios/form";
        }
    }

    @GetMapping("/usuarios/editar/{id}")
    public String editarUsuario(@PathVariable Long id,
                                Model model,
                                Authentication authentication,
                                RedirectAttributes redirectAttributes) {
        Usuario objetivo = usuarioService.buscarPorId(id);
        Usuario actor = obtenerActor(authentication);
        if (!usuarioService.puedeGestionarUsuario(objetivo, actor)) {
            redirectAttributes.addFlashAttribute("error", "No puedes modificar este usuario");
            return "redirect:/usuarios";
        }
        prepararFormulario(model, usuarioService.convertirADTO(objetivo), authentication, true);
        return "usuarios/form";
    }

    @PostMapping("/usuarios/editar/{id}")
    public String actualizarUsuario(@PathVariable Long id,
                                    @Valid @ModelAttribute("usuarioDTO") UsuarioDTO usuarioDTO,
                                    BindingResult bindingResult,
                                    Authentication authentication,
                                    Model model,
                                    RedirectAttributes redirectAttributes) {
        usuarioDTO.setId(id);
        if (bindingResult.hasErrors()) {
            prepararFormulario(model, usuarioDTO, authentication, true);
            return "usuarios/form";
        }

        try {
            usuarioService.editarUsuario(id, usuarioDTO, obtenerActor(authentication));
            redirectAttributes.addFlashAttribute("exito", "Usuario actualizado correctamente");
            return "redirect:/usuarios";
        } catch (IllegalArgumentException | AccessDeniedException ex) {
            model.addAttribute("error", ex.getMessage());
            prepararFormulario(model, usuarioDTO, authentication, true);
            return "usuarios/form";
        }
    }

    @PostMapping("/usuarios/desactivar/{id}")
    public String desactivarUsuario(@PathVariable Long id,
                                    Authentication authentication,
                                    RedirectAttributes redirectAttributes) {
        try {
            usuarioService.desactivarUsuario(id, obtenerActor(authentication));
            redirectAttributes.addFlashAttribute("exito", "Usuario desactivado correctamente");
        } catch (IllegalArgumentException | AccessDeniedException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/usuarios";
    }

    private void prepararFormulario(Model model, UsuarioDTO usuarioDTO, Authentication authentication, boolean edicion) {
        Usuario actor = obtenerActor(authentication);
        model.addAttribute("usuarioDTO", usuarioDTO);
        model.addAttribute("roles", usuarioService.rolesPermitidosPara(actor));
        model.addAttribute("edicion", edicion);
        model.addAttribute("titulo", edicion ? "Editar usuario" : "Nuevo usuario");
        model.addAttribute("action", edicion ? "/usuarios/editar/" + usuarioDTO.getId() : "/usuarios");
        model.addAttribute("usuarioActual", actor);
    }

    private Usuario obtenerActor(Authentication authentication) {
        return usuarioService.buscarPorEmail(authentication.getName());
    }
}
