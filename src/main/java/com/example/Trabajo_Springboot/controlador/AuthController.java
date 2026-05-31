package com.example.Trabajo_Springboot.controlador;

import com.example.Trabajo_Springboot.dominio.Usuario;
import com.example.Trabajo_Springboot.servicio.UsuarioService;
import org.springframework.security.authentication.AuthenticationTrustResolver;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    private final UsuarioService usuarioService;
    private final AuthenticationTrustResolver authenticationTrustResolver;

    public AuthController(UsuarioService usuarioService, AuthenticationTrustResolver authenticationTrustResolver) {
        this.usuarioService = usuarioService;
        this.authenticationTrustResolver = authenticationTrustResolver;
    }

    @GetMapping("/login")
    public String login(Authentication authentication) {
        if (authentication != null && authentication.isAuthenticated()
                && !authenticationTrustResolver.isAnonymous(authentication)) {
            return "redirect:/dashboard";
        }
        return "login";
    }

    @GetMapping("/cambiar-password")
    public String cambiarPassword(Authentication authentication, Model model) {
        Usuario usuario = usuarioService.buscarPorEmail(authentication.getName());
        model.addAttribute("usuario", usuario);
        return "cambiar-password";
    }

    @PostMapping("/cambiar-password")
    public String procesarCambioPassword(@RequestParam String nuevaPassword,
                                         @RequestParam String repetirPassword,
                                         Authentication authentication,
                                         Model model,
                                         RedirectAttributes redirectAttributes) {
        Usuario usuario = usuarioService.buscarPorEmail(authentication.getName());
        model.addAttribute("usuario", usuario);

        if (!StringUtils.hasText(nuevaPassword) || !StringUtils.hasText(repetirPassword)) {
            model.addAttribute("error", "Debes completar las dos contraseñas");
            return "cambiar-password";
        }
        if (!nuevaPassword.equals(repetirPassword)) {
            model.addAttribute("error", "Las contraseñas no coinciden");
            return "cambiar-password";
        }

        try {
            usuarioService.cambiarPassword(authentication.getName(), nuevaPassword);
            redirectAttributes.addFlashAttribute("exito", "Contraseña actualizada correctamente");
            return "redirect:/dashboard";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("error", ex.getMessage());
            return "cambiar-password";
        }
    }
}
