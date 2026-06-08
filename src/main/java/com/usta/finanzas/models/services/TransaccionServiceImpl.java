package com.usta.finanzas.models.services;

import com.usta.finanzas.entities.CategoriaEntity;
import com.usta.finanzas.entities.GastoEntity;
import com.usta.finanzas.entities.IngresoEntity;
import com.usta.finanzas.models.daos.CategoriaDao;
import com.usta.finanzas.models.daos.GastoDao;
import com.usta.finanzas.models.daos.IngresoDao;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class TransaccionServiceImpl implements TransaccionService {

    private final GastoDao     gastoDao;
    private final IngresoDao   ingresoDao;
    private final CategoriaDao categoriaDao;

    public TransaccionServiceImpl(GastoDao gastoDao,
                                  IngresoDao ingresoDao,
                                  CategoriaDao categoriaDao) {
        this.gastoDao     = gastoDao;
        this.ingresoDao   = ingresoDao;
        this.categoriaDao = categoriaDao;
    }

    // ── Consultas ──────────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public List<GastoEntity> getGastosMes(Long usuarioId, int mes, int anio) {
        return gastoDao.findByUsuarioIdAndMesAndAnioOrderByFechaDesc(usuarioId, mes, anio);
    }

    @Override
    @Transactional(readOnly = true)
    public List<IngresoEntity> getIngresosMes(Long usuarioId, int mes, int anio) {
        return ingresoDao.findByUsuarioIdAndMesAndAnioOrderByFechaDesc(usuarioId, mes, anio);
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal totalGastos(Long usuarioId, int mes, int anio) {
        BigDecimal total = gastoDao.sumByUsuarioAndMesAnio(usuarioId, mes, anio);
        return total != null ? total : BigDecimal.ZERO;
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal totalIngresos(Long usuarioId, int mes, int anio) {
        BigDecimal total = ingresoDao.sumByUsuarioAndMesAnio(usuarioId, mes, anio);
        return total != null ? total : BigDecimal.ZERO;
    }

    /**
     * Devuelve Map<día, monto> para gastos.
     *
     * IMPORTANTE: DAY(fecha) puede retornar Integer, Long o incluso Short según
     * el driver JDBC (PostgreSQL, MySQL, H2 difieren). SUM(monto) puede llegar
     * como BigDecimal, Double o Long. Se usa conversión segura vía Number para
     * evitar ClassCastException silencioso que dejaría el mapa vacío.
     */
    @Override
    @Transactional(readOnly = true)
    public Map<Integer, BigDecimal> gastosPorDia(Long usuarioId, int mes, int anio) {
        List<Object[]> filas = gastoDao.sumPorDia(usuarioId, mes, anio);
        Map<Integer, BigDecimal> mapa = new LinkedHashMap<>();
        for (Object[] f : filas) {
            // f[0] puede ser Integer, Long, Short — castear a Number es seguro
            int dia = ((Number) f[0]).intValue();

            // f[1] puede ser BigDecimal, Double, Long según el driver JDBC
            BigDecimal suma;
            if (f[1] instanceof BigDecimal) {
                suma = (BigDecimal) f[1];
            } else if (f[1] instanceof Number) {
                suma = BigDecimal.valueOf(((Number) f[1]).doubleValue());
            } else {
                suma = BigDecimal.ZERO;
            }

            mapa.put(dia, suma);
        }
        return mapa;
    }

    /**
     * Devuelve Map<día, monto> para ingresos.
     * Misma lógica de conversión segura que gastosPorDia.
     */
    @Override
    @Transactional(readOnly = true)
    public Map<Integer, BigDecimal> ingresosPorDia(Long usuarioId, int mes, int anio) {
        List<Object[]> filas = ingresoDao.sumPorDia(usuarioId, mes, anio);
        Map<Integer, BigDecimal> mapa = new LinkedHashMap<>();
        for (Object[] f : filas) {
            int dia = ((Number) f[0]).intValue();

            BigDecimal suma;
            if (f[1] instanceof BigDecimal) {
                suma = (BigDecimal) f[1];
            } else if (f[1] instanceof Number) {
                suma = BigDecimal.valueOf(((Number) f[1]).doubleValue());
            } else {
                suma = BigDecimal.ZERO;
            }

            mapa.put(dia, suma);
        }
        return mapa;
    }

    // ── CRUD Gastos ────────────────────────────────────────────────────────

    @Override
    public GastoEntity guardarGasto(GastoEntity gasto) {
        if (gasto.getFecha() == null) {
            gasto.setFecha(LocalDate.now());
        }
        return gastoDao.save(gasto);
    }

    @Override
    public void editarGasto(Long id, BigDecimal monto, Long categoriaId,
                            LocalDate fecha, String descripcion) {
        GastoEntity g = gastoDao.findById(id)
                .orElseThrow(() -> new RuntimeException("Gasto no encontrado: " + id));

        g.setMonto(monto);
        g.setFecha(fecha);
        g.setDescripcion(descripcion);

        CategoriaEntity cat = new CategoriaEntity();
        cat.setId(categoriaId);
        g.setCategoria(cat);

        gastoDao.save(g);
    }

    @Override
    public void eliminarGasto(Long id) {
        gastoDao.deleteById(id);
    }

    // ── CRUD Ingresos ──────────────────────────────────────────────────────

    @Override
    public IngresoEntity guardarIngreso(IngresoEntity ingreso) {
        if (ingreso.getFecha() == null) {
            ingreso.setFecha(LocalDate.now());
        }
        return ingresoDao.save(ingreso);
    }

    @Override
    public void editarIngreso(Long id, BigDecimal monto, Long categoriaId,
                              LocalDate fecha, String descripcion) {
        IngresoEntity i = ingresoDao.findById(id)
                .orElseThrow(() -> new RuntimeException("Ingreso no encontrado: " + id));

        i.setMonto(monto);
        i.setFecha(fecha);
        i.setDescripcion(descripcion);

        CategoriaEntity cat = new CategoriaEntity();
        cat.setId(categoriaId);
        i.setCategoria(cat);

        ingresoDao.save(i);
    }

    @Override
    public void eliminarIngreso(Long id) {
        ingresoDao.deleteById(id);
    }
}