package com.example.Trabajo_Springboot.controlador;

import com.example.Trabajo_Springboot.dominio.Rol;
import com.example.Trabajo_Springboot.dominio.Usuario;
import com.example.Trabajo_Springboot.servicio.UsuarioService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    private final UsuarioService usuarioService;

    public DashboardController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping("/")
    public String inicio() {
        return "redirect:/dashboard";
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication) {
        Usuario usuario = usuarioService.buscarPorEmail(authentication.getName());
        if (usuario.getRol() == Rol.SUPERADMIN) {
            return "redirect:/dashboard/superadmin";
        }
        if (usuario.getRol() == Rol.ADMIN) {
            return "redirect:/dashboard/admin";
        }
        return "redirect:/dashboard/usuario";
    }

    @GetMapping("/dashboard/superadmin")
    @PreAuthorize("hasRole('SUPERADMIN')")
    public String dashboardSuperadmin(Authentication authentication, Model model) {
        prepararDashboard(authentication, model, "Panel completo");
        return "dashboard";
    }

    @GetMapping("/dashboard/admin")
    @PreAuthorize("hasAnyRole('ADMIN','SUPERADMIN')")
    public String dashboardAdmin(Authentication authentication, Model model) {
        prepararDashboard(authentication, model, "Panel de administracion");
        return "dashboard";
    }

    @GetMapping("/dashboard/usuario")
    public String dashboardUsuario(Authentication authentication, Model model) {
        prepararDashboard(authentication, model, "Panel de usuario");
        return "dashboard";
    }

    private void prepararDashboard(Authentication authentication, Model model, String panel) {
        Usuario usuario = usuarioService.buscarPorEmail(authentication.getName());
        model.addAttribute("usuario", usuario);
        model.addAttribute("panel", panel);
    }
}
