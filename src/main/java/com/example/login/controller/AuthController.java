package com.example.login.controller;

import com.example.login.dto.RegistroDto;
import com.example.login.service.UsuarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.Objects;

/**
 * Vistas públicas: login y registro.
 * El POST de /login NO se programa aquí: lo procesa Spring Security (loginProcessingUrl).
 */
@Controller
@RequiredArgsConstructor
public class AuthController {

    private final UsuarioService usuarioService;

    // ------------------------- LOGIN -------------------------
    @GetMapping("/login")
    public String login(Authentication authentication) {
        // Para visitantes anónimos "authentication" es null; si ya inició sesión, lo mandamos al home
        if (authentication != null) {
            return "redirect:/home";
        }
        return "login";
    }

    // ------------------------- REGISTRO -------------------------
    @GetMapping("/registro")
    public String mostrarRegistro(Authentication authentication, Model model) {
        if (authentication != null) {
            return "redirect:/home";
        }
        model.addAttribute("registroDto", new RegistroDto());
        return "registro";
    }

    @PostMapping("/registro")
    public String procesarRegistro(@Valid @ModelAttribute("registroDto") RegistroDto registroDto,
                                   BindingResult result) {

        // Validaciones que dependen de más de un campo o de la base de datos
        if (!result.hasFieldErrors("confirmPassword")
                && !Objects.equals(registroDto.getPassword(), registroDto.getConfirmPassword())) {
            result.rejectValue("confirmPassword", "password.noCoincide", "Las contraseñas no coinciden");
        }
        if (!result.hasFieldErrors("email") && usuarioService.existeEmail(registroDto.getEmail())) {
            result.rejectValue("email", "email.duplicado", "Ya existe una cuenta con este correo");
        }

        // Si hay errores, se vuelve a mostrar el formulario con los mensajes
        if (result.hasErrors()) {
            return "registro";
        }

        usuarioService.registrar(registroDto);
        return "redirect:/login?registrado"; // patrón Post-Redirect-Get
    }
}
