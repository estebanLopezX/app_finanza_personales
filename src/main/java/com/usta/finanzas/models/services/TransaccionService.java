package com.usta.finanzas.models.services;

import com.usta.finanzas.entities.GastoEntity;
import com.usta.finanzas.entities.IngresoEntity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface TransaccionService {

    // ── Consultas ──────────────────────────────────────────

    /** Lista de gastos del usuario para un mes/año dado */
    List<GastoEntity> getGastosMes(Long usuarioId, int mes, int anio);

    /** Lista de ingresos del usuario para un mes/año dado */
    List<IngresoEntity> getIngresosMes(Long usuarioId, int mes, int anio);

    /** Suma total de gastos del mes */
    BigDecimal totalGastos(Long usuarioId, int mes, int anio);

    /** Suma total de ingresos del mes */
    BigDecimal totalIngresos(Long usuarioId, int mes, int anio);

    /**
     * Gastos agrupados por día del mes.
     * Clave: día (1-31), Valor: monto total gastado ese día.
     */
    Map<Integer, BigDecimal> gastosPorDia(Long usuarioId, int mes, int anio);

    /**
     * Ingresos agrupados por día del mes.
     * Clave: día (1-31), Valor: monto total recibido ese día.
     */
    Map<Integer, BigDecimal> ingresosPorDia(Long usuarioId, int mes, int anio);

    // ── CRUD Gastos ────────────────────────────────────────

    GastoEntity guardarGasto(GastoEntity gasto);

    void editarGasto(Long id, BigDecimal monto, Long categoriaId,
                     LocalDate fecha, String descripcion);

    void eliminarGasto(Long id);

    // ── CRUD Ingresos ──────────────────────────────────────

    IngresoEntity guardarIngreso(IngresoEntity ingreso);

    void editarIngreso(Long id, BigDecimal monto, Long categoriaId,
                       LocalDate fecha, String descripcion);

    void eliminarIngreso(Long id);
}