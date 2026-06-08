package com.usta.finanzas.models.services;

import com.usta.finanzas.entities.AporteMetaEntity;
import com.usta.finanzas.entities.MetaAhorroEntity;
import com.usta.finanzas.models.daos.AporteMetaDao;
import com.usta.finanzas.models.daos.MetaAhorroDao;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
@Transactional
public class MetaServiceImpl implements MetaService {

    private final MetaAhorroDao metaDao;
    private final AporteMetaDao aporteDao;

    public MetaServiceImpl(MetaAhorroDao metaDao, AporteMetaDao aporteDao) {
        this.metaDao   = metaDao;
        this.aporteDao = aporteDao;
    }

    // ── Consultas ──────────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public List<MetaAhorroEntity> getMetasByUsuario(Long usuarioId) {
        return metaDao.findByUsuarioIdOrderByFechaCreacionDesc(usuarioId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MetaAhorroEntity> getMetasActivas(Long usuarioId) {
        return metaDao.findByUsuarioIdAndCompletadaFalseOrderByFechaLimiteAsc(usuarioId);
    }

    @Override
    @Transactional(readOnly = true)
    public MetaAhorroEntity getMetaById(Long id) {
        return metaDao.findById(id)
                .orElseThrow(() -> new RuntimeException("Meta no encontrada: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<AporteMetaEntity> getAportesByMeta(Long metaId) {
        return aporteDao.findByMetaIdOrderByFechaDesc(metaId);
    }

    /**
     * Evolución acumulada del ahorro por mes para una meta.
     * Agrupa aportes por "YYYY-MM" y acumula el monto.
     */
    @Override
    @Transactional(readOnly = true)
    public Map<String, BigDecimal> evolucionAhorro(Long metaId) {
        List<AporteMetaEntity> aportes = aporteDao.findByMetaIdOrderByFechaAsc(metaId);
        Map<String, BigDecimal> acumulado = new LinkedHashMap<>();
        BigDecimal suma = BigDecimal.ZERO;
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM");

        for (AporteMetaEntity a : aportes) {
            String clave = a.getFecha().format(fmt);
            suma = suma.add(a.getMonto());
            acumulado.put(clave, suma);
        }
        return acumulado;
    }

    /**
     * Racha actual: días consecutivos (hasta hoy) con al menos un aporte
     * en cualquier meta del usuario.
     */
    @Override
    @Transactional(readOnly = true)
    public int rachaActual(Long usuarioId) {
        List<LocalDate> fechas = aporteDao.findFechasDistintasByUsuario(usuarioId);
        if (fechas == null || fechas.isEmpty()) return 0;

        Set<LocalDate> set = new HashSet<>(fechas);
        int racha = 0;
        LocalDate dia = LocalDate.now();

        while (set.contains(dia)) {
            racha++;
            dia = dia.minusDays(1);
        }
        return racha;
    }

    /**
     * Actividad anual: para cada día de los últimos 365 días,
     * cuántos aportes registró el usuario (todas las metas).
     */
    @Override
    @Transactional(readOnly = true)
    public Map<String, Integer> actividadAnual(Long usuarioId) {
        LocalDate desde = LocalDate.now().minusDays(364);
        List<Object[]> filas = aporteDao.countAportesPorDia(usuarioId, desde);

        Map<String, Integer> mapa = new LinkedHashMap<>();
        for (Object[] f : filas) {
            String fecha = f[0].toString();
            int count = ((Number) f[1]).intValue();
            mapa.put(fecha, count);
        }
        return mapa;
    }

    // ── CRUD Metas ─────────────────────────────────────────────────────────

    @Override
    public MetaAhorroEntity guardarMeta(MetaAhorroEntity meta) {
        if (meta.getMontoActual() == null) meta.setMontoActual(BigDecimal.ZERO);
        if (meta.getCompletada() == null)  meta.setCompletada(false);
        return metaDao.save(meta);
    }

    @Override
    public void editarMeta(Long id, String nombre, String descripcion,
                           BigDecimal montoObjetivo, LocalDate fechaLimite) {
        MetaAhorroEntity m = getMetaById(id);
        m.setNombre(nombre);
        m.setDescripcion(descripcion);
        m.setMontoObjetivo(montoObjetivo);
        m.setFechaLimite(fechaLimite);
        if (m.getMontoActual().compareTo(m.getMontoObjetivo()) >= 0) {
            m.setCompletada(true);
        }
        metaDao.save(m);
    }

    @Override
    public void eliminarMeta(Long id) {
        metaDao.deleteById(id);
    }

    @Override
    public void marcarCompletada(Long id, boolean completada) {
        MetaAhorroEntity m = getMetaById(id);
        m.setCompletada(completada);
        metaDao.save(m);
    }

    // ── Aportes ────────────────────────────────────────────────────────────

    @Override
    public AporteMetaEntity registrarAporte(Long metaId, BigDecimal monto,
                                            String descripcion, LocalDate fecha) {
        MetaAhorroEntity meta = getMetaById(metaId);

        AporteMetaEntity aporte = new AporteMetaEntity();
        aporte.setMeta(meta);
        aporte.setMonto(monto);
        aporte.setDescripcion(descripcion);
        aporte.setFecha(fecha != null ? fecha : LocalDate.now());

        aporteDao.save(aporte);

        BigDecimal nuevoTotal = meta.getMontoActual().add(monto);
        meta.setMontoActual(nuevoTotal);

        if (nuevoTotal.compareTo(meta.getMontoObjetivo()) >= 0) {
            meta.setCompletada(true);
        }
        metaDao.save(meta);

        return aporte;
    }

    @Override
    public void eliminarAporte(Long aporteId) {
        AporteMetaEntity aporte = aporteDao.findById(aporteId)
                .orElseThrow(() -> new RuntimeException("Aporte no encontrado: " + aporteId));

        MetaAhorroEntity meta = aporte.getMeta();
        BigDecimal nuevoTotal = meta.getMontoActual().subtract(aporte.getMonto());
        if (nuevoTotal.compareTo(BigDecimal.ZERO) < 0) nuevoTotal = BigDecimal.ZERO;
        meta.setMontoActual(nuevoTotal);

        if (nuevoTotal.compareTo(meta.getMontoObjetivo()) < 0) {
            meta.setCompletada(false);
        }
        metaDao.save(meta);
        aporteDao.deleteById(aporteId);
    }
}