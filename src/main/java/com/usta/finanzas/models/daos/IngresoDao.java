package com.usta.finanzas.models.daos;

import com.usta.finanzas.entities.IngresoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface IngresoDao extends JpaRepository<IngresoEntity, Long> {

    // Todos los ingresos de un usuario ordenados por fecha descendente
    List<IngresoEntity> findByUsuarioIdOrderByFechaDesc(Long usuarioId);

    // Ingresos de un usuario en un rango de fechas
    List<IngresoEntity> findByUsuarioIdAndFechaBetweenOrderByFechaDesc(
            Long usuarioId, LocalDate desde, LocalDate hasta);

    // Ingresos de un usuario por categoría
    List<IngresoEntity> findByUsuarioIdAndCategoriaId(Long usuarioId, Long categoriaId);

    // Ingresos de un usuario en un mes y año específico
    @Query("""
        SELECT i FROM IngresoEntity i
        WHERE i.usuario.id = :usuarioId
        AND MONTH(i.fecha) = :mes
        AND YEAR(i.fecha) = :anio
        ORDER BY i.fecha DESC
    """)
    List<IngresoEntity> findByUsuarioIdAndMesAndAnio(
            @Param("usuarioId") Long usuarioId,
            @Param("mes") int mes,
            @Param("anio") int anio);

    // Suma total de ingresos de un usuario en un mes y año
    @Query("""
        SELECT COALESCE(SUM(i.monto), 0) FROM IngresoEntity i
        WHERE i.usuario.id = :usuarioId
        AND MONTH(i.fecha) = :mes
        AND YEAR(i.fecha) = :anio
    """)
    BigDecimal sumMontoByUsuarioIdAndMesAndAnio(
            @Param("usuarioId") Long usuarioId,
            @Param("mes") int mes,
            @Param("anio") int anio);

    // --- 1. Total de ingresos del mes/año para un usuario ---
    @Query("""
        SELECT COALESCE(SUM(i.monto), 0)
        FROM IngresoEntity i
        WHERE i.usuario.id = :usuarioId
          AND MONTH(i.fecha) = :mes
          AND YEAR(i.fecha)  = :anio
    """)
    BigDecimal sumByUsuarioAndMesAnio(@Param("usuarioId") Long usuarioId,
                                      @Param("mes")       int mes,
                                      @Param("anio")      int anio);

    // --- 2. Total de ingresos del mes anterior (para calcular variación %) ---
    @Query("""
        SELECT COALESCE(SUM(i.monto), 0)
        FROM IngresoEntity i
        WHERE i.usuario.id = :usuarioId
          AND MONTH(i.fecha) = :mes
          AND YEAR(i.fecha)  = :anio
    """)
    BigDecimal sumMesAnterior(@Param("usuarioId") Long usuarioId,
                              @Param("mes")       int mes,
                              @Param("anio")      int anio);



    // ═══════════════════════════════════════════════════════════════════════════
//  QUERIES a agregar en IngresoDao (JPA Repository)
// ═══════════════════════════════════════════════════════════════════════════

    @Query("""
    SELECT i FROM IngresoEntity i
    WHERE i.usuario.id = :uid
    AND MONTH(i.fecha) = :mes AND YEAR(i.fecha) = :anio
    ORDER BY i.fecha DESC
""")
    List<IngresoEntity> findByUsuarioIdAndMesAndAnioOrderByFechaDesc(
            @Param("uid") Long uid,
            @Param("mes") int mes,
            @Param("anio") int anio);

    /**
     * Suma de ingresos agrupada por día del mes.
     * Devuelve List<Object[]> donde [0]=día(int), [1]=suma(BigDecimal)
     */

    @Query("""
    SELECT DAY(i.fecha), SUM(i.monto)
    FROM IngresoEntity i
    WHERE i.usuario.id = :uid
    AND MONTH(i.fecha) = :mes AND YEAR(i.fecha) = :anio
    GROUP BY DAY(i.fecha)
    ORDER BY DAY(i.fecha)
""")
    List<Object[]> sumPorDia(
            @Param("uid") Long uid,
            @Param("mes") int mes,
            @Param("anio") int anio);


}
