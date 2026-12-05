package com.example.login.config;

import com.example.login.model.Rol;
import com.example.login.model.Usuario;
import com.example.login.repository.RolRepository;
import com.example.login.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.HashSet;
import java.util.Set;

/**
 * Se ejecuta al arrancar la aplicación:
 *  - Crea los roles ROLE_USER y ROLE_ADMIN si no existen.
 *  - Crea un administrador de prueba (si app.seed.admin-enabled=true).
 *
 * Es idempotente: se puede ejecutar varias veces (útil con MySQL, donde los datos persisten).
 */
@Configuration
public class DataInitializer {

    // Credenciales del admin de prueba. Cámbialas o desactiva el seed en producción.
    private static final String ADMIN_EMAIL = "admin@demo.com";
    private static final String ADMIN_PASSWORD = "Admin1234";

    @Bean
    CommandLineRunner cargarDatosIniciales(RolRepository rolRepository,
                                           UsuarioRepository usuarioRepository,
                                           PasswordEncoder passwordEncoder,
                                           @Value("${app.seed.admin-enabled:true}") boolean crearAdmin) {
        return args -> {
            Rol rolUser = rolRepository.findByNombre(Rol.ROLE_USER)
                    .orElseGet(() -> rolRepository.save(new Rol(null, Rol.ROLE_USER)));
            Rol rolAdmin = rolRepository.findByNombre(Rol.ROLE_ADMIN)
                    .orElseGet(() -> rolRepository.save(new Rol(null, Rol.ROLE_ADMIN)));

            if (crearAdmin && !usuarioRepository.existsByEmail(ADMIN_EMAIL)) {
                Usuario admin = Usuario.builder()
                        .nombre("Administrador")
                        .email(ADMIN_EMAIL)
                        .password(passwordEncoder.encode(ADMIN_PASSWORD))
                        .roles(new HashSet<>(Set.of(rolAdmin, rolUser)))
                        .build();
                usuarioRepository.save(admin);
            }
        };
    }
}
