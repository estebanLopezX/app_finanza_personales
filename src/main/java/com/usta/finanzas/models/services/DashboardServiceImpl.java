package com.usta.finanzas.models.services;

import com.usta.finanzas.models.daos.GastoDao;
import com.usta.finanzas.models.daos.IngresoDao;
import com.usta.finanzas.models.daos.PresupuestoDao;
import com.usta.finanzas.models.dtos.DistribucionGastoDTO;
import com.usta.finanzas.models.dtos.PresupuestoAvanceDTO;
import com.usta.finanzas.models.dtos.ResumenFinancieroDTO;
import com.usta.finanzas.entities.PresupuestoEntity;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

@Service
public class DashboardServiceImpl implements DashboardService {

    // Paleta de colores en el orden que se asignan a las categorías
    private static final String[] PALETA = {
            "#12a39f", "#793eec", "#ef3f77",
            "#f9b725", "#4a6bf2", "#109f9d"
    };

    // Emojis de ejemplo por nombre de categoría (puedes enriquecerlo)
    private static final java.util.Map<String, String> ICONOS = java.util.Map.of(
            "Alimentación", "🛒",
            "Transporte",   "🚌",
            "Entretenimiento", "🎬",
            "Salud",        "💊",
            "Educación",    "📚",
            "Ropa",         "👗",
            "Servicios",    "💡",
            "Ahorro",       "🏦"
    );

    private final GastoDao       gastoDao;
    private final IngresoDao     ingresoDao;
    private final PresupuestoDao presupuestoDao;

    public DashboardServiceImpl(GastoDao gastoDao,
                                IngresoDao ingresoDao,
                                PresupuestoDao presupuestoDao) {
        this.gastoDao       = gastoDao;
        this.ingresoDao     = ingresoDao;
        this.presupuestoDao = presupuestoDao;
    }

    // --------------------------------------------------
    @Override
    public ResumenFinancieroDTO getResumenMensual(Long usuarioId, int mes, int anio) {

        BigDecimal totalIngresos = ingresoDao.sumByUsuarioAndMesAnio(usuarioId, mes, anio);
        BigDecimal totalGastos   = gastoDao.sumByUsuarioAndMesAnio(usuarioId, mes, anio);
        BigDecimal balance       = totalIngresos.subtract(totalGastos);

        // Calcular mes anterior
        int mesAnterior  = (mes == 1) ? 12 : mes - 1;
        int anioAnterior = (mes == 1) ? anio - 1 : anio;

        BigDecimal ingresosAnt = ingresoDao.sumMesAnterior(usuarioId, mesAnterior, anioAnterior);
        BigDecimal gastosAnt   = gastoDao.sumByUsuarioAndMesAnio(usuarioId, mesAnterior, anioAnterior);
        BigDecimal balanceAnt  = ingresosAnt.subtract(gastosAnt);

        double variacion = 0.0;
        if (balanceAnt.compareTo(BigDecimal.ZERO) != 0) {
            variacion = balance.subtract(balanceAnt)
                    .divide(balanceAnt.abs(), 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100))
                    .doubleValue();
        }

        return new ResumenFinancieroDTO(totalIngresos, totalGastos, balance,
                Math.round(variacion * 100.0) / 100.0);
    }

    // --------------------------------------------------
    @Override
    public List<DistribucionGastoDTO> getDistribucionGastos(Long usuarioId, int mes, int anio) {

        List<Object[]> filas     = gastoDao.sumByCategoria(usuarioId, mes, anio);
        List<DistribucionGastoDTO> resultado = new ArrayList<>();

        // Calcular total para los porcentajes
        BigDecimal total = filas.stream()
                .map(f -> (BigDecimal) f[2])
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        for (int i = 0; i < filas.size(); i++) {
            Object[] fila = filas.get(i);

            Long       catId    = ((Number) fila[0]).longValue();
            String     catNomb  = (String)    fila[1];
            BigDecimal gastado  = (BigDecimal) fila[2];

            double pct = 0.0;
            if (total.compareTo(BigDecimal.ZERO) != 0) {
                pct = gastado.divide(total, 4, RoundingMode.HALF_UP)
                        .multiply(BigDecimal.valueOf(100))
                        .doubleValue();
                pct = Math.round(pct * 10.0) / 10.0;
            }

            String color = PALETA[i % PALETA.length];

            resultado.add(new DistribucionGastoDTO(catId, catNomb, gastado, pct, color));
        }

        return resultado;
    }

    // --------------------------------------------------
    @Override
    public List<PresupuestoAvanceDTO> getPresupuestosConAvance(Long usuarioId, int mes, int anio) {

        List<PresupuestoEntity> presupuestos =
                presupuestoDao.findByUsuarioIdAndMesAndAnio(usuarioId, mes, anio);

        List<PresupuestoAvanceDTO> resultado = new ArrayList<>();

        for (PresupuestoEntity p : presupuestos) {

            Long catId = p.getCategoria().getId();

            BigDecimal gastado = gastoDao.sumByCategoriaAndMesAnio(usuarioId, catId, mes, anio);

            double pct = 0.0;
            if (p.getMontoLimite().compareTo(BigDecimal.ZERO) != 0) {
                pct = gastado.divide(p.getMontoLimite(), 4, RoundingMode.HALF_UP)
                        .multiply(BigDecimal.valueOf(100))
                        .doubleValue();
                pct = Math.round(pct * 10.0) / 10.0;
            }

            PresupuestoAvanceDTO dto = new PresupuestoAvanceDTO();
            dto.setPresupuestoId(p.getId());
            dto.setCategoriaId(catId);
            dto.setCategoriaNombre(p.getCategoria().getNombre());
            dto.setIcono(ICONOS.getOrDefault(p.getCategoria().getNombre(), "📦"));
            dto.setMontoLimite(p.getMontoLimite());
            dto.setMontoGastado(gastado);
            dto.setPorcentajeUsado(pct);
            dto.setAlertaPorcentaje(p.getAlertaPorcentaje());

            resultado.add(dto);
        }

        return resultado;
    }
}