package com.usta.finanzas.controllers;

import com.usta.finanzas.entities.AporteMetaEntity;
import com.usta.finanzas.entities.MetaAhorroEntity;
import com.usta.finanzas.entities.UsuarioEntity;
import com.usta.finanzas.models.daos.UsuarioDao;
import com.usta.finanzas.models.services.MetaService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/metas")
public class MetaController {

    private final MetaService  metaService;
    private final UsuarioDao   usuarioDao;
    private final ObjectMapper objectMapper;

    public MetaController(MetaService metaService,
                          UsuarioDao usuarioDao,
                          ObjectMapper objectMapper) {
        this.metaService  = metaService;
        this.usuarioDao   = usuarioDao;
        this.objectMapper = objectMapper;
    }

    // ─────────────────────────────────────────
    //  GET /metas
    // ─────────────────────────────────────────
    @GetMapping
    public String index(Model model) throws JsonProcessingException {

        Long uid = usuarioActual().getId();

        List<MetaAhorroEntity> todasMetas   = metaService.getMetasByUsuario(uid);
        List<MetaAhorroEntity> metasActivas = metaService.getMetasActivas(uid);

        // ✅ Calcular porcentaje por meta (esto faltaba)
        Map<Long, Integer> porcentaje = new HashMap<>();
        for (MetaAhorroEntity m : todasMetas) {
            int pct = 0;
            if (m.getMontoObjetivo() != null && m.getMontoObjetivo().compareTo(BigDecimal.ZERO) > 0
                    && m.getMontoActual() != null) {
                pct = m.getMontoActual()
                        .multiply(BigDecimal.valueOf(100))
                        .divide(m.getMontoObjetivo(), 0, RoundingMode.HALF_UP)
                        .min(BigDecimal.valueOf(100))
                        .intValue();
            }
            porcentaje.put(m.getId(), pct);
        }

        // ✅ Calcular clases de barra
        Map<Long, String> claseBarra = new HashMap<>();
        for (MetaAhorroEntity m : todasMetas) {
            String clase;
            if (Boolean.TRUE.equals(m.getCompletada())) {
                clase = "barra-completada";
            } else {
                int index = todasMetas.indexOf(m);
                clase = switch (index % 5) {
                    case 0 -> "barra-gradiente-0";
                    case 1 -> "barra-gradiente-1";
                    case 2 -> "barra-gradiente-2";
                    case 3 -> "barra-gradiente-3";
                    default -> "barra-gradiente-4";
                };
            }
            claseBarra.put(m.getId(), clase);
        }

        // ✅ Calcular colores de texto
        Map<Long, String> claseColorTexto = new HashMap<>();
        for (MetaAhorroEntity m : todasMetas) {
            String color;
            if (Boolean.TRUE.equals(m.getCompletada())) {
                color = "#2dd4bf";
            } else {
                int index = todasMetas.indexOf(m);
                color = switch (index % 5) {
                    case 0 -> "#a78bfa";
                    case 1 -> "#5277d4";
                    case 2 -> "#f8b527";
                    case 3 -> "#f8b527";
                    default -> "#11a29f";
                };
            }
            claseColorTexto.put(m.getId(), color);
        }

        int rachaActual = metaService.rachaActual(uid);
        Map<String, Integer> actividadAnual = metaService.actividadAnual(uid);

        // Precarga evolución de la primera meta para el gráfico principal
        String evolucionJson = "{}";
        Long primeraMetaId = null;
        if (!todasMetas.isEmpty()) {
            primeraMetaId = todasMetas.get(0).getId();
            Map<String, BigDecimal> evolucion = metaService.evolucionAhorro(primeraMetaId);
            evolucionJson = objectMapper.writeValueAsString(evolucion);
        }

        // ✅ Agregar todos los atributos al model
        model.addAttribute("metas", todasMetas);
        model.addAttribute("metasActivas", metasActivas);
        model.addAttribute("nuevaMeta", new MetaAhorroEntity());
        model.addAttribute("porcentaje", porcentaje);  // ← ESTO ES CRÍTICO
        model.addAttribute("rachaActual", rachaActual);
        model.addAttribute("actividadJson", objectMapper.writeValueAsString(actividadAnual));
        model.addAttribute("evolucionJson", evolucionJson);
        model.addAttribute("primeraMetaId", primeraMetaId);
        model.addAttribute("metasParaAporte", todasMetas);
        model.addAttribute("claseBarra", claseBarra);
        model.addAttribute("claseColorTexto", claseColorTexto);

        return "dashboard/metas";
    }

    // ─────────────────────────────────────────
    //  AJAX GET /metas/{id}/evolucion
    // ─────────────────────────────────────────
    @GetMapping("/{id}/evolucion")
    @ResponseBody
    public Map<String, BigDecimal> evolucionMeta(@PathVariable Long id) {
        return metaService.evolucionAhorro(id);
    }

    // ─────────────────────────────────────────
    //  AJAX GET /metas/{id}/aportes
    // ─────────────────────────────────────────
    @GetMapping("/{id}/aportes")
    @ResponseBody
    public List<AporteMetaEntity> aportesMeta(@PathVariable Long id) {
        return metaService.getAportesByMeta(id);
    }

    // ─────────────────────────────────────────
    //  POST /metas/guardar
    // ─────────────────────────────────────────
    @PostMapping("/guardar")
    public String guardarMeta(@ModelAttribute MetaAhorroEntity meta,
                              RedirectAttributes ra) {
        try {
            meta.setUsuario(usuarioActual());
            metaService.guardarMeta(meta);
            ra.addFlashAttribute("ok", "Meta creada correctamente ✅");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Error al crear la meta: " + e.getMessage());
        }
        return "redirect:/metas";
    }

    // ─────────────────────────────────────────
    //  POST /metas/editar/{id}
    // ─────────────────────────────────────────
    @PostMapping("/editar/{id}")
    public String editarMeta(@PathVariable Long id,
                             @RequestParam String nombre,
                             @RequestParam(required = false) String descripcion,
                             @RequestParam BigDecimal montoObjetivo,
                             @RequestParam(required = false) String fechaLimite,
                             RedirectAttributes ra) {
        try {
            LocalDate fecha = (fechaLimite != null && !fechaLimite.isBlank())
                    ? LocalDate.parse(fechaLimite) : null;
            metaService.editarMeta(id, nombre, descripcion, montoObjetivo, fecha);
            ra.addFlashAttribute("ok", "Meta actualizada ✅");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Error al editar: " + e.getMessage());
        }
        return "redirect:/metas";
    }

    // ─────────────────────────────────────────
    //  POST /metas/eliminar/{id}
    // ─────────────────────────────────────────
    @PostMapping("/eliminar/{id}")
    public String eliminarMeta(@PathVariable Long id, RedirectAttributes ra) {
        try {
            metaService.eliminarMeta(id);
            ra.addFlashAttribute("ok", "Meta eliminada");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Error al eliminar");
        }
        return "redirect:/metas";
    }

    // ─────────────────────────────────────────
    //  POST /metas/aportes/registrar
    // ─────────────────────────────────────────
    @PostMapping("/aportes/registrar")
    public String registrarAporte(@RequestParam Long metaId,
                                  @RequestParam BigDecimal monto,
                                  @RequestParam(required = false) String descripcion,
                                  @RequestParam(required = false) String fecha,
                                  RedirectAttributes ra) {
        try {
            LocalDate fechaAporte = (fecha != null && !fecha.isBlank())
                    ? LocalDate.parse(fecha) : LocalDate.now();
            metaService.registrarAporte(metaId, monto, descripcion, fechaAporte);
            ra.addFlashAttribute("ok", "¡Aporte registrado! 💪");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Error al registrar aporte: " + e.getMessage());
        }
        return "redirect:/metas";
    }

    // ─────────────────────────────────────────
    //  POST /metas/aportes/eliminar/{id}
    // ─────────────────────────────────────────
    @PostMapping("/aportes/eliminar/{id}")
    public String eliminarAporte(@PathVariable Long id, RedirectAttributes ra) {
        try {
            metaService.eliminarAporte(id);
            ra.addFlashAttribute("ok", "Aporte eliminado");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Error al eliminar aporte");
        }
        return "redirect:/metas";
    }

    // ─────────────────────────────────────────
    //  Helper
    // ─────────────────────────────────────────
    private UsuarioEntity usuarioActual() {
        String email = SecurityContextHolder.getContext()
                .getAuthentication().getName();
        return usuarioDao.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));
    }
}