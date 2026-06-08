package com.usta.finanzas.controllers;

import com.usta.finanzas.entities.GastoEntity;
import com.usta.finanzas.entities.IngresoEntity;
import com.usta.finanzas.entities.UsuarioEntity;
import com.usta.finanzas.models.daos.CategoriaDao;
import com.usta.finanzas.models.daos.UsuarioDao;
import com.usta.finanzas.models.services.TransaccionService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/transacciones")
public class TransaccionController {

    private final TransaccionService transaccionService;
    private final CategoriaDao       categoriaDao;
    private final UsuarioDao         usuarioDao;
    private final ObjectMapper       objectMapper;

    public TransaccionController(TransaccionService transaccionService,
                                 CategoriaDao categoriaDao,
                                 UsuarioDao usuarioDao,
                                 ObjectMapper objectMapper) {
        this.transaccionService = transaccionService;
        this.categoriaDao       = categoriaDao;
        this.usuarioDao         = usuarioDao;
        this.objectMapper       = objectMapper;
    }

    // ─────────────────────────────────────────
    //  GET /transacciones
    // ─────────────────────────────────────────
    @GetMapping
    public String index(@RequestParam(defaultValue = "0")  int mes,
                        @RequestParam(defaultValue = "0")  int anio,
                        Model model) throws JsonProcessingException {

        UsuarioEntity usuario = usuarioActual();
        Long uid = usuario.getId();

        LocalDate hoy = LocalDate.now();
        if (mes  == 0) mes  = hoy.getMonthValue();
        if (anio == 0) anio = hoy.getYear();

        // ── Listas de transacciones ──
        List<GastoEntity>   gastos   = transaccionService.getGastosMes(uid, mes, anio);
        List<IngresoEntity> ingresos = transaccionService.getIngresosMes(uid, mes, anio);

        // ── Totales ──
        BigDecimal totalGastos   = transaccionService.totalGastos(uid, mes, anio);
        BigDecimal totalIngresos = transaccionService.totalIngresos(uid, mes, anio);

        // ── Datos por día para las gráficas ──
        Map<Integer, BigDecimal> gastosPorDia   = transaccionService.gastosPorDia(uid, mes, anio);
        Map<Integer, BigDecimal> ingresosPorDia = transaccionService.ingresosPorDia(uid, mes, anio);

        // Convertir a Map<Integer, Long> para que el JSON quede limpio:
        // {"7": 180000, "3": 95000} en lugar de {"7": 180000.00, "3": 95000.00}
        // Chart.js maneja mejor enteros y evita problemas de parsing en el frontend.
        Map<Integer, Long> gastosPorDiaLong   = toMapLong(gastosPorDia);
        Map<Integer, Long> ingresosPorDiaLong = toMapLong(ingresosPorDia);

        // ── Categorías para los selects ──
        model.addAttribute("catGasto",   categoriaDao.findByTipo("GASTO"));
        model.addAttribute("catIngreso", categoriaDao.findByTipo("INGRESO"));

        // ── Objetos nuevos para formularios ──
        model.addAttribute("nuevoGasto",   new GastoEntity());
        model.addAttribute("nuevoIngreso", new IngresoEntity());

        // ── Datos de la vista ──
        model.addAttribute("gastos",              gastos);
        model.addAttribute("ingresos",            ingresos);
        model.addAttribute("totalGastos",         totalGastos);
        model.addAttribute("totalIngresos",       totalIngresos);
        model.addAttribute("gastosPorDiaJson",    objectMapper.writeValueAsString(gastosPorDiaLong));
        model.addAttribute("ingresosPorDiaJson",  objectMapper.writeValueAsString(ingresosPorDiaLong));
        model.addAttribute("mesActual",           mes);
        model.addAttribute("anioActual",          anio);

        return "dashboard/transacciones";
    }

    /**
     * Convierte Map<Integer, BigDecimal> a Map<Integer, Long> redondeando cada valor.
     * Esto garantiza que el JSON final no tenga decimales: {"7":180000} no {"7":180000.00}
     */
    private Map<Integer, Long> toMapLong(Map<Integer, BigDecimal> origen) {
        Map<Integer, Long> resultado = new LinkedHashMap<>();
        for (Map.Entry<Integer, BigDecimal> e : origen.entrySet()) {
            resultado.put(e.getKey(), e.getValue().setScale(0, java.math.RoundingMode.HALF_UP).longValue());
        }
        return resultado;
    }

    // ─────────────────────────────────────────
    //  POST /gastos/guardar
    // ─────────────────────────────────────────
    @PostMapping("/gastos/guardar")
    public String guardarGasto(@ModelAttribute GastoEntity gasto, RedirectAttributes ra) {
        try {
            gasto.setUsuario(usuarioActual());
            transaccionService.guardarGasto(gasto);
            ra.addFlashAttribute("ok", "Gasto registrado correctamente ✅");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Error al guardar el gasto: " + e.getMessage());
        }
        return "redirect:/transacciones";
    }

    // ─────────────────────────────────────────
    //  POST /gastos/editar/{id}
    // ─────────────────────────────────────────
    @PostMapping("/gastos/editar/{id}")
    public String editarGasto(@PathVariable Long id,
                              @RequestParam BigDecimal monto,
                              @RequestParam Long categoriaId,
                              @RequestParam String fecha,
                              @RequestParam(required = false) String titulo,
                              @RequestParam(required = false) String descripcion,
                              RedirectAttributes ra) {
        try {
            transaccionService.editarGasto(id, monto, categoriaId, LocalDate.parse(fecha), descripcion);
            ra.addFlashAttribute("ok", "Gasto actualizado ✅");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Error al editar: " + e.getMessage());
        }
        return "redirect:/transacciones";
    }

    // ─────────────────────────────────────────
    //  POST /gastos/eliminar/{id}
    // ─────────────────────────────────────────
    @PostMapping("/gastos/eliminar/{id}")
    public String eliminarGasto(@PathVariable Long id, RedirectAttributes ra) {
        try {
            transaccionService.eliminarGasto(id);
            ra.addFlashAttribute("ok", "Gasto eliminado");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Error al eliminar");
        }
        return "redirect:/transacciones";
    }

    // ─────────────────────────────────────────
    //  POST /ingresos/guardar
    // ─────────────────────────────────────────
    @PostMapping("/ingresos/guardar")
    public String guardarIngreso(@ModelAttribute IngresoEntity ingreso, RedirectAttributes ra) {
        try {
            ingreso.setUsuario(usuarioActual());
            transaccionService.guardarIngreso(ingreso);
            ra.addFlashAttribute("ok", "Ingreso registrado correctamente ✅");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Error al guardar el ingreso: " + e.getMessage());
        }
        return "redirect:/transacciones";
    }

    // ─────────────────────────────────────────
    //  POST /ingresos/editar/{id}
    // ─────────────────────────────────────────
    @PostMapping("/ingresos/editar/{id}")
    public String editarIngreso(@PathVariable Long id,
                                @RequestParam BigDecimal monto,
                                @RequestParam Long categoriaId,
                                @RequestParam String fecha,
                                @RequestParam(required = false) String titulo,
                                @RequestParam(required = false) String descripcion,
                                RedirectAttributes ra) {
        try {
            transaccionService.editarIngreso(id, monto, categoriaId, LocalDate.parse(fecha), descripcion);
            ra.addFlashAttribute("ok", "Ingreso actualizado ✅");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Error al editar: " + e.getMessage());
        }
        return "redirect:/transacciones";
    }

    // ─────────────────────────────────────────
    //  POST /ingresos/eliminar/{id}
    // ─────────────────────────────────────────
    @PostMapping("/ingresos/eliminar/{id}")
    public String eliminarIngreso(@PathVariable Long id, RedirectAttributes ra) {
        try {
            transaccionService.eliminarIngreso(id);
            ra.addFlashAttribute("ok", "Ingreso eliminado");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Error al eliminar");
        }
        return "redirect:/transacciones";
    }

    // ─────────────────────────────────────────
    //  Helpers
    // ─────────────────────────────────────────
    private UsuarioEntity usuarioActual() {
        String email = SecurityContextHolder.getContext()
                .getAuthentication().getName();
        return usuarioDao.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));
    }
}