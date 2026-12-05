package com.example.login.controller;

import com.example.login.model.Usuario;
import com.example.login.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

/**
 * Páginas privadas. SecurityConfig exige autenticación para todo lo que no sea público,
 * así que aquí "authentication" nunca es null.
 */
@Controller
@RequiredArgsConstructor
public class HomeController {

    private final UsuarioService usuarioService;

    /** La raíz redirige a /home (si no hay sesión, Spring Security lo envía antes al login). */
    @GetMapping("/")
    public String raiz() {
        return "redirect:/home";
    }

    @GetMapping("/home")
    public String home(Authentication authentication, Model model) {
        String email = authentication.getName(); // el "username" del login = el correo

        // Buscamos el nombre real para saludar; si no se encuentra, mostramos el correo
        String nombre = usuarioService.buscarPorEmail(email)
                .map(Usuario::getNombre)
                .orElse(email);

        List<String> roles = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .toList();

        model.addAttribute("nombre", nombre);
        model.addAttribute("roles", roles);
        return "home";
    }
}
