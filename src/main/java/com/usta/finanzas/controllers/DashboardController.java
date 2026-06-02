package com.usta.finanzas.controllers;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.usta.finanzas.entities.UsuarioEntity;
import com.usta.finanzas.models.daos.UsuarioDao;
import com.usta.finanzas.models.dtos.DistribucionGastoDTO;
import com.usta.finanzas.models.dtos.PresupuestoAvanceDTO;
import com.usta.finanzas.models.dtos.ResumenFinancieroDTO;
import com.usta.finanzas.models.services.DashboardService;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;



import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;
    private final ObjectMapper objectMapper;
    private final UsuarioDao usuarioDao;

    public DashboardController(DashboardService dashboardService,
                               ObjectMapper objectMapper, UsuarioDao usuarioDao) {
        this.dashboardService = dashboardService;
        this.objectMapper     = objectMapper;
        this.usuarioDao = usuarioDao;
    }

    @GetMapping
    public String index(Model model) throws JsonProcessingException {

        // ✅ Obtener el email del usuario autenticado por Spring Security
        String email = SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();

        // ✅ Buscar el usuario completo en la BD
        UsuarioEntity usuario = usuarioDao.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));

        LocalDate hoy  = LocalDate.now();
        int mes        = hoy.getMonthValue();
        int anio       = hoy.getYear();
        Long usuarioId = usuario.getId();

        ResumenFinancieroDTO resumen =
                dashboardService.getResumenMensual(usuarioId, mes, anio);

        List<DistribucionGastoDTO> distribucion =
                dashboardService.getDistribucionGastos(usuarioId, mes, anio);

        List<PresupuestoAvanceDTO> presupuestos =
                dashboardService.getPresupuestosConAvance(usuarioId, mes, anio);

        String distribucionJson = objectMapper.writeValueAsString(distribucion);

        model.addAttribute("usuario",                usuario);
        model.addAttribute("resumen",                resumen);
        model.addAttribute("distribucionGastos",     distribucion);
        model.addAttribute("distribucionGastosJson", distribucionJson);
        model.addAttribute("presupuestosConAvance",  presupuestos);

        return "dashboard/dashboard";
    }
}