package com.example.login.repository;

import com.example.login.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    /** Usado por el login: carga el usuario a partir de su correo. */
    Optional<Usuario> findByEmail(String email);

    /** Usado por el registro: evita correos duplicados. */
    boolean existsByEmail(String email);
}
