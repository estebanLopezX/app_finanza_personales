package com.usta.finanzas.models.services;

import com.usta.finanzas.entities.AporteMetaEntity;
import com.usta.finanzas.entities.MetaAhorroEntity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface MetaService {

    // ── Consultas ──────────────────────────────────────────────────────────

    /** Todas las metas del usuario (activas + completadas). */
    List<MetaAhorroEntity> getMetasByUsuario(Long usuarioId);

    /** Metas activas (no completadas) del usuario. */
    List<MetaAhorroEntity> getMetasActivas(Long usuarioId);

    /** Busca una meta por id. */
    MetaAhorroEntity getMetaById(Long id);

    /** Lista de aportes de una meta, ordenados por fecha desc. */
    List<AporteMetaEntity> getAportesByMeta(Long metaId);

    /**
     * Evolución acumulada del ahorro de una meta por mes.
     * Retorna Map<"YYYY-MM", monto_acumulado>.
     */
    Map<String, BigDecimal> evolucionAhorro(Long metaId);

    /**
     * Racha actual de días consecutivos con al menos un aporte
     * (considerando todas las metas del usuario).
     */
    int rachaActual(Long usuarioId);

    /**
     * Mapa de actividad tipo GitHub: fecha ISO → cantidad de aportes ese día.
     * Cubre los últimos 365 días.
     */
    Map<String, Integer> actividadAnual(Long usuarioId);

    // ── CRUD Metas ─────────────────────────────────────────────────────────

    MetaAhorroEntity guardarMeta(MetaAhorroEntity meta);

    void editarMeta(Long id, String nombre, String descripcion,
                    BigDecimal montoObjetivo, LocalDate fechaLimite);

    void eliminarMeta(Long id);

    void marcarCompletada(Long id, boolean completada);

    // ── Aportes ────────────────────────────────────────────────────────────

    /**
     * Registra un aporte a una meta y actualiza monto_actual.
     * Si monto_actual >= monto_objetivo marca la meta como completada.
     */
    AporteMetaEntity registrarAporte(Long metaId, BigDecimal monto,
                                     String descripcion, LocalDate fecha);

    void eliminarAporte(Long aporteId);
}