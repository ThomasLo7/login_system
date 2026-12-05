package com.example.login.config;

import org.springframework.boot.autoconfigure.security.servlet.PathRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Configuración de seguridad (estilo Spring Security 6: sin WebSecurityConfigurerAdapter
 * y con la DSL de lambdas, sin métodos deprecados).
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    /**
     * Codificador de contraseñas. BCrypt genera un "salt" aleatorio por contraseña,
     * por eso dos usuarios con la misma clave tienen hashes distintos.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Cadena de filtros: define qué rutas son públicas, cuáles privadas y cómo funcionan login/logout.
     * El UserDetailsService (UsuarioService) se detecta automáticamente.
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // ---------- Reglas de acceso (se evalúan en orden) ----------
                .authorizeHttpRequests(auth -> auth
                        // Recursos estáticos: /css/**, /js/**, /images/**, /webjars/**, favicon
                        .requestMatchers(PathRequest.toStaticResources().atCommonLocations()).permitAll()
                        // Páginas públicas (/error evita que un error muestre el login en vez del mensaje)
                        .requestMatchers("/login", "/registro", "/error").permitAll()
                        // Ejemplo de ruta restringida por rol (hasRole añade el prefijo ROLE_ solo)
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        // Todo lo demás (/home, /...) exige haber iniciado sesión
                        .anyRequest().authenticated()
                )

                // ---------- Formulario de login ----------
                .formLogin(form -> form
                        .loginPage("/login")              // página propia (GET)
                        .loginProcessingUrl("/login")     // Spring Security procesa el POST aquí
                        .defaultSuccessUrl("/home", true) // destino tras login correcto
                        .failureUrl("/login?error")       // destino si las credenciales fallan
                        .permitAll()
                )

                // ---------- Cierre de sesión (por POST; el CSRF está activo por defecto) ----------
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout")
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID")
                        .permitAll()
                );

        return http.build();
    }
}
