package com.usta.finanzas.controllers;

import com.usta.finanzas.entities.CategoriaEntity;
import com.usta.finanzas.entities.PresupuestoEntity;
import com.usta.finanzas.entities.UsuarioEntity;
import com.usta.finanzas.models.daos.GastoDao;
import com.usta.finanzas.models.daos.PresupuestoDao;
import com.usta.finanzas.models.daos.UsuarioDao;
import com.usta.finanzas.models.services.CategoriaService;
import com.usta.finanzas.models.services.PresupuestoService;
import jakarta.validation.Valid;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/topes")
public class TopesController {

    private final PresupuestoService  presupuestoService;
    private final PresupuestoDao      presupuestoDao;
    private final CategoriaService    categoriaService;
    private final GastoDao            gastoDao;
    private final UsuarioDao          usuarioDao;

    public TopesController(PresupuestoService presupuestoService,
                           PresupuestoDao presupuestoDao,
                           CategoriaService categoriaService,
                           GastoDao gastoDao,
                           UsuarioDao usuarioDao) {
        this.presupuestoService = presupuestoService;
        this.presupuestoDao     = presupuestoDao;
        this.categoriaService   = categoriaService;
        this.gastoDao           = gastoDao;
        this.usuarioDao         = usuarioDao;
    }

    private UsuarioEntity usuarioActual() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return usuarioDao.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));
    }

    @GetMapping
    public String index(@RequestParam(required = false) Integer mes,
                        @RequestParam(required = false) Integer anio,
                        Model model) {

        UsuarioEntity usuario = usuarioActual();
        Long uid = usuario.getId();

        LocalDate hoy = LocalDate.now();
        int mesActual  = (mes  != null) ? mes  : hoy.getMonthValue();
        int anioActual = (anio != null) ? anio : hoy.getYear();

        List<PresupuestoEntity> presupuestos =
                presupuestoDao.findByUsuarioIdAndMesAndAnio(uid, mesActual, anioActual);

        // Usar Long (id) como llave para evitar hashCode circular
        Map<Long, BigDecimal> gastoReal  = new LinkedHashMap<>();
        Map<Long, Integer>    porcentaje = new LinkedHashMap<>();

        for (PresupuestoEntity p : presupuestos) {
            BigDecimal gastado = gastoDao.sumByCategoriaAndMesAnio(
                    uid, p.getCategoria().getId(), mesActual, anioActual);
            gastoReal.put(p.getId(), gastado);
            int pct = p.getMontoLimite().compareTo(BigDecimal.ZERO) > 0
                    ? gastado.multiply(BigDecimal.valueOf(100))
                    .divide(p.getMontoLimite(), 0, RoundingMode.HALF_UP)
                    .intValue()
                    : 0;
            porcentaje.put(p.getId(), Math.min(pct, 100));
        }

        List<CategoriaEntity> catGasto = categoriaService.listByUsuarioAndTipo(uid, "gasto");

        model.addAttribute("usuario",      usuario);
        model.addAttribute("presupuestos", presupuestos);
        model.addAttribute("gastoReal",    gastoReal);
        model.addAttribute("porcentaje",   porcentaje);
        model.addAttribute("catGasto",     catGasto);
        model.addAttribute("mesActual",    mesActual);
        model.addAttribute("anioActual",   anioActual);
        model.addAttribute("nuevo",        new PresupuestoEntity());
        return "dashboard/topes";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute("nuevo") PresupuestoEntity presupuesto,
                          BindingResult br,
                          RedirectAttributes ra) {
        if (br.hasErrors()) {
            ra.addFlashAttribute("error", "Revisa los campos.");
            return "redirect:/topes";
        }
        try {
            presupuesto.setUsuario(usuarioActual());
            presupuestoService.save(presupuesto);
            ra.addFlashAttribute("ok", "Presupuesto guardado.");
        } catch (RuntimeException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/topes";
    }

    @PostMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id, RedirectAttributes ra) {
        presupuestoService.delete(id);
        ra.addFlashAttribute("ok", "Presupuesto eliminado.");
        return "redirect:/topes";
    }

    @PostMapping("/editar/{id}")
    public String editar(@PathVariable Long id,
                         @RequestParam BigDecimal montoLimite,
                         @RequestParam int alertaPorcentaje,
                         RedirectAttributes ra) {
        PresupuestoEntity p = presupuestoDao.findById(id)
                .orElseThrow(() -> new RuntimeException("No encontrado"));

        // Verificar que pertenece al usuario actual
        UsuarioEntity usuario = usuarioActual();
        if (!p.getUsuario().getId().equals(usuario.getId())) {
            ra.addFlashAttribute("error", "No autorizado.");
            return "redirect:/topes";
        }

        p.setMontoLimite(montoLimite);
        p.setAlertaPorcentaje(alertaPorcentaje);
        presupuestoService.save(p);
        ra.addFlashAttribute("ok", "Presupuesto actualizado.");
        return "redirect:/topes";
    }
}