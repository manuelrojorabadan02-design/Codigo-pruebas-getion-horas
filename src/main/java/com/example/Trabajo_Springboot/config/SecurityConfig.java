package com.example.Trabajo_Springboot.config;

import com.example.Trabajo_Springboot.servicio.CustomUserDetailsService;
import com.example.Trabajo_Springboot.servicio.UsuarioService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationTrustResolver;
import org.springframework.security.authentication.AuthenticationTrustResolverImpl;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                   CustomUserDetailsService customUserDetailsService,
                                                   UsuarioService usuarioService,
                                                   AuthenticationTrustResolver authenticationTrustResolver,
                                                   AuthenticationSuccessHandler authenticationSuccessHandler)
            throws Exception {
        PasswordChangeFilter passwordChangeFilter = new PasswordChangeFilter(usuarioService, authenticationTrustResolver);

        http
                .userDetailsService(customUserDetailsService)
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/css/**", "/js/**", "/images/**", "/webjars/**", "/favicon.ico").permitAll()
                        .requestMatchers("/login").permitAll()
                        .requestMatchers("/usuarios", "/usuarios/**", "/admin/**").hasAnyRole("ADMIN", "SUPERADMIN")
                        .requestMatchers("/mis-horas", "/mis-horas/**").hasAnyRole("USUARIO", "ADMIN", "SUPERADMIN")
                        .requestMatchers("/", "/dashboard/**", "/cambiar-password").authenticated()
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .usernameParameter("email")
                        .passwordParameter("password")
                        .successHandler(authenticationSuccessHandler)
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout")
                        .permitAll()
                )
                .addFilterAfter(passwordChangeFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public AuthenticationSuccessHandler authenticationSuccessHandler(UsuarioService usuarioService) {
        return (request, response, authentication) -> {
            String contextPath = request.getContextPath();
            if (usuarioService.debeCambiarPassword(authentication.getName())) {
                response.sendRedirect(contextPath + "/cambiar-password");
                return;
            }
            response.sendRedirect(contextPath + "/dashboard");
        };
    }

    @Bean
    public AuthenticationTrustResolver authenticationTrustResolver() {
        return new AuthenticationTrustResolverImpl();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
