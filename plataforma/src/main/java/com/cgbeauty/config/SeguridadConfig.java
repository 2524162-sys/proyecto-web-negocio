package com.cgbeauty.config;

import com.cgbeauty.repository.UsuarioRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SeguridadConfig {

    @Bean
    public SecurityFilterChain filtro(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                // Páginas que cualquiera puede ver sin iniciar sesión
                                .requestMatchers("/", "/css/**", "/img/**", "/fotos/**", "/servicios", "/registro", "/login").permitAll()
                // Solo la administradora
                .requestMatchers("/admin/**").hasRole("ADMIN")
                // Todo lo demás pide iniciar sesión
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")              // nuestra página de login bonita
                .usernameParameter("email")       // se entra con el correo
                // Al entrar: la administradora va a su panel, las clientas a su tarjeta
                .successHandler((request, response, auth) -> {
                    boolean esAdmin = auth.getAuthorities().stream()
                        .anyMatch(permiso -> permiso.getAuthority().equals("ROLE_ADMIN"));
                    response.sendRedirect(request.getContextPath() + (esAdmin ? "/admin" : "/mi-tarjeta"));
                })
                .failureUrl("/login?error")
                .permitAll()
            )
            .logout(logout -> logout.logoutSuccessUrl("/"));
        return http.build();
    }

    // Guarda las contraseñas encriptadas (nunca en texto normal)
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Le dice a Spring cómo buscar a una usuaria por su correo
    @Bean
    public UserDetailsService userDetailsService(UsuarioRepository repo) {
        return email -> repo.findByEmail(email.trim().toLowerCase())
            .map(u -> User.withUsername(u.getEmail())
                .password(u.getPassword())
                .roles(u.getRol())
                .build())
            .orElseThrow(() -> new UsernameNotFoundException("No existe: " + email));
    }
}