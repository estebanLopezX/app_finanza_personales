package com.usta.finanzas.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class IndexController {

    @GetMapping("/")
    public String index(Model model) {

        // Colores manuales por ahora
        model.addAttribute("fondoPrimario", "#111827");
        model.addAttribute("fondoSecundario", "#1F2937");

        return "dashboard/dashboard";
    }

}