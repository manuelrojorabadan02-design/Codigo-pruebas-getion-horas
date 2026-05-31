package com.example.Trabajo_Springboot.controlador;

import com.example.Trabajo_Springboot.dominio.EstadoRegistro;
import com.example.Trabajo_Springboot.dominio.RegistroHoras;
import com.example.Trabajo_Springboot.dominio.Usuario;
import com.example.Trabajo_Springboot.dto.RegistroHorasDTO;
import com.example.Trabajo_Springboot.servicio.RegistroHorasService;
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
public class RegistroHorasController {

    private final RegistroHorasService registroHorasService;
    private final UsuarioService usuarioService;

    public RegistroHorasController(RegistroHorasService registroHorasService, UsuarioService usuarioService) {
        this.registroHorasService = registroHorasService;
        this.usuarioService = usuarioService;
    }

    @GetMapping("/mis-horas")
    public String misHoras(Model model, Authentication authentication) {
        model.addAttribute("registros", registroHorasService.listarRegistrosDelUsuarioAutenticado(authentication.getName()));
        model.addAttribute("usuario", usuarioService.buscarPorEmail(authentication.getName()));
        return "horas/mis-horas";
    }

    @GetMapping("/mis-horas/nuevo")
    public String nuevoRegistro(Model model, Authentication authentication) {
        prepararFormularioUsuario(model, new RegistroHorasDTO(), authentication, false);
        return "horas/form";
    }

    @PostMapping("/mis-horas")
    public String crearRegistro(@Valid @ModelAttribute("registroHorasDTO") RegistroHorasDTO registroHorasDTO,
                                BindingResult bindingResult,
                                Authentication authentication,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            prepararFormularioUsuario(model, registroHorasDTO, authentication, false);
            return "horas/form";
        }

        try {
            registroHorasService.crearRegistroSemanalConDias(registroHorasDTO, authentication.getName());
            redirectAttributes.addFlashAttribute("exito", "Registro de horas creado como borrador");
            return "redirect:/mis-horas";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("error", ex.getMessage());
            prepararFormularioUsuario(model, registroHorasDTO, authentication, false);
            return "horas/form";
        }
    }

    @GetMapping("/mis-horas/editar/{id}")
    public String editarRegistro(@PathVariable Long id,
                                 Model model,
                                 Authentication authentication,
                                 RedirectAttributes redirectAttributes) {
        try {
            RegistroHoras registro = registroHorasService.buscarPropio(id, authentication.getName());
            if (!esEditablePorUsuario(registro)) {
                redirectAttributes.addFlashAttribute("error", "Solo puedes editar registros en borrador o rechazados");
                return "redirect:/mis-horas";
            }
            prepararFormularioUsuario(model, registroHorasService.convertirADTO(registro), authentication, true);
            return "horas/form";
        } catch (AccessDeniedException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
            return "redirect:/mis-horas";
        }
    }

    @PostMapping("/mis-horas/editar/{id}")
    public String actualizarRegistro(@PathVariable Long id,
                                     @Valid @ModelAttribute("registroHorasDTO") RegistroHorasDTO registroHorasDTO,
                                     BindingResult bindingResult,
                                     Authentication authentication,
                                     Model model,
                                     RedirectAttributes redirectAttributes) {
        registroHorasDTO.setId(id);
        if (bindingResult.hasErrors()) {
            prepararFormularioUsuario(model, registroHorasDTO, authentication, true);
            return "horas/form";
        }

        try {
            registroHorasService.editarRegistro(id, registroHorasDTO, authentication.getName());
            redirectAttributes.addFlashAttribute("exito", "Registro actualizado correctamente");
            return "redirect:/mis-horas";
        } catch (IllegalArgumentException | AccessDeniedException ex) {
            model.addAttribute("error", ex.getMessage());
            prepararFormularioUsuario(model, registroHorasDTO, authentication, true);
            return "horas/form";
        }
    }

    @PostMapping("/mis-horas/eliminar/{id}")
    public String eliminarRegistro(@PathVariable Long id,
                                   Authentication authentication,
                                   RedirectAttributes redirectAttributes) {
        try {
            registroHorasService.eliminarRegistro(id, authentication.getName());
            redirectAttributes.addFlashAttribute("exito", "Registro eliminado correctamente");
        } catch (IllegalArgumentException | AccessDeniedException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/mis-horas";
    }

    @PostMapping("/mis-horas/enviar/{id}")
    public String enviarRegistro(@PathVariable Long id,
                                 Authentication authentication,
                                 RedirectAttributes redirectAttributes) {
        try {
            registroHorasService.enviarRegistro(id, authentication.getName());
            redirectAttributes.addFlashAttribute("exito", "Registro enviado para revision");
        } catch (IllegalArgumentException | AccessDeniedException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/mis-horas";
    }

    @GetMapping("/admin/horas")
    @PreAuthorize("hasAnyRole('ADMIN','SUPERADMIN')")
    public String adminHoras(Model model, Authentication authentication) {
        model.addAttribute("registros", registroHorasService.listarTodosRegistrosParaAdmin());
        model.addAttribute("usuario", usuarioService.buscarPorEmail(authentication.getName()));
        return "horas/admin-horas";
    }

    @GetMapping("/admin/horas/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','SUPERADMIN')")
    public String detalleHoras(@PathVariable Long id, Model model, Authentication authentication) {
        model.addAttribute("registro", registroHorasService.buscarPorId(id));
        model.addAttribute("usuario", usuarioService.buscarPorEmail(authentication.getName()));
        return "horas/detalle";
    }

    @GetMapping("/admin/horas/editar/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','SUPERADMIN')")
    public String editarRegistroAdmin(@PathVariable Long id,
                                      Model model,
                                      Authentication authentication,
                                      RedirectAttributes redirectAttributes) {
        RegistroHoras registro = registroHorasService.buscarPorId(id);
        if (registro.getEstado() == EstadoRegistro.APROBADO) {
            redirectAttributes.addFlashAttribute("error", "No se pueden editar registros aprobados");
            return "redirect:/admin/horas/" + id;
        }
        prepararFormularioAdmin(model, registroHorasService.convertirADTO(registro), authentication);
        return "horas/form";
    }

    @PostMapping("/admin/horas/editar/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','SUPERADMIN')")
    public String actualizarRegistroAdmin(@PathVariable Long id,
                                          @Valid @ModelAttribute("registroHorasDTO") RegistroHorasDTO registroHorasDTO,
                                          BindingResult bindingResult,
                                          Authentication authentication,
                                          Model model,
                                          RedirectAttributes redirectAttributes) {
        registroHorasDTO.setId(id);
        if (bindingResult.hasErrors()) {
            prepararFormularioAdmin(model, registroHorasDTO, authentication);
            return "horas/form";
        }

        try {
            registroHorasService.editarRegistroAdmin(id, registroHorasDTO);
            redirectAttributes.addFlashAttribute("exito", "Registro modificado por administracion");
            return "redirect:/admin/horas/" + id;
        } catch (IllegalArgumentException ex) {
            model.addAttribute("error", ex.getMessage());
            prepararFormularioAdmin(model, registroHorasDTO, authentication);
            return "horas/form";
        }
    }

    @PostMapping("/admin/horas/aprobar/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','SUPERADMIN')")
    public String aprobarRegistro(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            registroHorasService.aprobarRegistro(id);
            redirectAttributes.addFlashAttribute("exito", "Registro aprobado");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/horas";
    }

    @PostMapping("/admin/horas/rechazar/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','SUPERADMIN')")
    public String rechazarRegistro(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            registroHorasService.rechazarRegistro(id);
            redirectAttributes.addFlashAttribute("exito", "Registro rechazado");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/horas";
    }

    @PostMapping("/admin/horas/eliminar/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','SUPERADMIN')")
    public String eliminarRegistroAdmin(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            registroHorasService.eliminarRegistroAdmin(id);
            redirectAttributes.addFlashAttribute("exito", "Registro eliminado por administracion");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/horas";
    }

    private void prepararFormularioUsuario(Model model, RegistroHorasDTO dto, Authentication authentication, boolean edicion) {
        Usuario usuario = usuarioService.buscarPorEmail(authentication.getName());
        model.addAttribute("registroHorasDTO", dto);
        model.addAttribute("usuario", usuario);
        model.addAttribute("adminMode", false);
        model.addAttribute("edicion", edicion);
        model.addAttribute("titulo", edicion ? "Editar registro semanal" : "Nuevo registro semanal");
        model.addAttribute("action", edicion ? "/mis-horas/editar/" + dto.getId() : "/mis-horas");
        model.addAttribute("volver", "/mis-horas");
    }

    private void prepararFormularioAdmin(Model model, RegistroHorasDTO dto, Authentication authentication) {
        Usuario usuario = usuarioService.buscarPorEmail(authentication.getName());
        model.addAttribute("registroHorasDTO", dto);
        model.addAttribute("usuario", usuario);
        model.addAttribute("adminMode", true);
        model.addAttribute("edicion", true);
        model.addAttribute("titulo", "Modificar registro desde administracion");
        model.addAttribute("action", "/admin/horas/editar/" + dto.getId());
        model.addAttribute("volver", "/admin/horas/" + dto.getId());
    }

    private boolean esEditablePorUsuario(RegistroHoras registro) {
        return registro.getEstado() == EstadoRegistro.BORRADOR || registro.getEstado() == EstadoRegistro.RECHAZADO;
    }
}
