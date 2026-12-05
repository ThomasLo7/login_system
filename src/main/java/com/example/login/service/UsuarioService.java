package com.example.login.service;

import com.example.login.dto.RegistroDto;
import com.example.login.model.Rol;
import com.example.login.model.Usuario;
import com.example.login.repository.RolRepository;
import com.example.login.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Servicio central de usuarios:
 *  1) Implementa UserDetailsService -> Spring Security lo usa en el login para cargar al usuario.
 *     Al existir este bean y un PasswordEncoder, Spring Security configura solo el
 *     proveedor de autenticación (DaoAuthenticationProvider), no hace falta declararlo.
 *  2) Registra usuarios nuevos encriptando su contraseña con BCrypt.
 */
@Service
@RequiredArgsConstructor
public class UsuarioService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder; // bean BCrypt definido en SecurityConfig

    // ------------------------------------------------------------------
    //  Login: Spring Security llama a este método con el valor del campo "username" del formulario
    // ------------------------------------------------------------------
    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Usuario usuario = usuarioRepository.findByEmail(normalizar(email))
                .orElseThrow(() -> new UsernameNotFoundException("No existe un usuario con el correo: " + email));

        // Convertimos los roles de la BD en "authorities" de Spring Security
        List<SimpleGrantedAuthority> authorities = usuario.getRoles().stream()
                .map(rol -> new SimpleGrantedAuthority(rol.getNombre()))
                .toList();

        // Spring Security compara la contraseña ingresada con este hash usando el PasswordEncoder
        return User.builder()
                .username(usuario.getEmail())
                .password(usuario.getPassword())
                .authorities(authorities)
                .disabled(!usuario.isEnabled())
                .build();
    }

    // ------------------------------------------------------------------
    //  Registro
    // ------------------------------------------------------------------
    @Transactional
    public Usuario registrar(RegistroDto dto) {
        String email = normalizar(dto.getEmail());

        if (usuarioRepository.existsByEmail(email)) {
            throw new IllegalStateException("Ya existe una cuenta con el correo " + email);
        }

        // Todo usuario nuevo recibe ROLE_USER (si el rol aún no existe, se crea)
        Rol rolUser = rolRepository.findByNombre(Rol.ROLE_USER)
                .orElseGet(() -> rolRepository.save(new Rol(null, Rol.ROLE_USER)));

        Usuario usuario = Usuario.builder()
                .nombre(dto.getNombre().trim())
                .email(email)
                .password(passwordEncoder.encode(dto.getPassword())) // se guarda el hash, nunca el texto plano
                .roles(new HashSet<>(Set.of(rolUser)))
                .build();

        return usuarioRepository.save(usuario);
    }

    // ------------------------------------------------------------------
    //  Consultas auxiliares
    // ------------------------------------------------------------------
    @Transactional(readOnly = true)
    public boolean existeEmail(String email) {
        return usuarioRepository.existsByEmail(normalizar(email));
    }

    @Transactional(readOnly = true)
    public Optional<Usuario> buscarPorEmail(String email) {
        return usuarioRepository.findByEmail(normalizar(email));
    }

    /** Quita espacios y pasa a minúsculas para que "Ana@Mail.com" y "ana@mail.com" sean el mismo usuario. */
    private String normalizar(String email) {
        return email == null ? "" : email.trim().toLowerCase();
    }
}
