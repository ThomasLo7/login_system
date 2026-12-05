package com.example.login.repository;

import com.example.login.model.Rol;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RolRepository extends JpaRepository<Rol, Long> {

    /** Busca un rol por su nombre, p. ej. "ROLE_USER". */
    Optional<Rol> findByNombre(String nombre);
}
