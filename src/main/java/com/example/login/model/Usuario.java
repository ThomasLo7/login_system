package com.example.login.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;

/**
 * Usuario de la aplicación. El correo electrónico se usa como "username" para iniciar sesión.
 * Nota: la tabla se llama "usuarios" porque "user" es palabra reservada en varias bases de datos.
 */
@Entity
@Table(name = "usuarios")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Nombre para mostrar en la interfaz. */
    @Column(nullable = false, length = 100)
    private String nombre;

    /** Identificador de login. Único y siempre guardado en minúsculas. */
    @Column(nullable = false, unique = true, length = 150)
    private String email;

    /** Hash BCrypt (60 caracteres). Nunca se guarda la contraseña en texto plano. */
    @Column(nullable = false, length = 100)
    private String password;

    /** Si es false, Spring Security rechaza el login de este usuario. */
    @Builder.Default
    @Column(nullable = false)
    private boolean enabled = true;

    /**
     * Relación muchos-a-muchos con Rol mediante la tabla intermedia "usuarios_roles".
     * EAGER: los roles se cargan junto con el usuario, necesario al autenticar.
     */
    @Builder.Default
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "usuarios_roles",
            joinColumns = @JoinColumn(name = "usuario_id"),
            inverseJoinColumns = @JoinColumn(name = "rol_id"))
    private Set<Rol> roles = new HashSet<>();
}
