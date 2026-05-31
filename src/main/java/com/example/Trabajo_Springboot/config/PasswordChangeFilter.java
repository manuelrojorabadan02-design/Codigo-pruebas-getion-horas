package com.example.Trabajo_Springboot.config;

import com.example.Trabajo_Springboot.servicio.UsuarioService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.security.authentication.AuthenticationTrustResolver;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

public class PasswordChangeFilter extends OncePerRequestFilter {

    private final UsuarioService usuarioService;
    private final AuthenticationTrustResolver authenticationTrustResolver;

    public PasswordChangeFilter(UsuarioService usuarioService,
                                AuthenticationTrustResolver authenticationTrustResolver) {
        this.usuarioService = usuarioService;
        this.authenticationTrustResolver = authenticationTrustResolver;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getServletPath();
        return path.equals("/login")
                || path.equals("/logout")
                || path.equals("/cambiar-password")
                || path.startsWith("/css/")
                || path.startsWith("/js/")
                || path.startsWith("/images/")
                || path.startsWith("/webjars/")
                || path.equals("/favicon.ico");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null
                && authentication.isAuthenticated()
                && !authenticationTrustResolver.isAnonymous(authentication)
                && usuarioService.debeCambiarPassword(authentication.getName())) {
            response.sendRedirect(request.getContextPath() + "/cambiar-password");
            return;
        }
        filterChain.doFilter(request, response);
    }
}
