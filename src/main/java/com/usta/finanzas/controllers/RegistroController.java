package com.usta.finanzas.controllers;

import com.usta.finanzas.models.services.RegistroService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class RegistroController {

    private final RegistroService registroService;

    public RegistroController(RegistroService registroService) {
        this.registroService = registroService;
    }

    @GetMapping("/registro")
    public String mostrarRegistro() {
        return "session"; // → templates/session.html
    }

    @PostMapping("/registro")
    public String procesarRegistro(
            @RequestParam String nombre,
            @RequestParam String email,
            @RequestParam String password,
            @RequestParam String confirmPassword,
            @RequestParam(required = false) String avatar,
            Model model) {

        // Validar que las contraseñas coincidan
        if (!password.equals(confirmPassword)) {
            model.addAttribute("error", "Las contraseñas no coinciden.");
            return "session";
        }

        // Validar que el email no esté registrado
        if (registroService.emailExiste(email)) {
            model.addAttribute("error", "Ya existe una cuenta con ese correo.");
            return "session";
        }

        // Guardar en BD
        registroService.registrar(nombre, email, password, avatar);

        // Redirigir al login con mensaje de éxito
        return "redirect:/login?registrado=true";
    }
}