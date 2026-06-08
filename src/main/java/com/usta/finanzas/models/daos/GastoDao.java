package com.usta.finanzas.models.daos;
import com.usta.finanzas.entities.GastoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface GastoDao extends JpaRepository<GastoEntity, Long> {

    // Todos los gastos de un usuario ordenados por fecha descendente
    List<GastoEntity> findByUsuarioIdOrderByFechaDesc(Long usuarioId);

    // Gastos de un usuario en un rango de fechas
    List<GastoEntity> findByUsuarioIdAndFechaBetweenOrderByFechaDesc(
            Long usuarioId, LocalDate desde, LocalDate hasta);

    // Gastos de un usuario por categoría
    List<GastoEntity> findByUsuarioIdAndCategoriaId(Long usuarioId, Long categoriaId);

    // Gastos de un usuario en un mes y año específico
    @Query("""
        SELECT g FROM GastoEntity g
        WHERE g.usuario.id = :usuarioId
        AND MONTH(g.fecha) = :mes
        AND YEAR(g.fecha) = :anio
        ORDER BY g.fecha DESC
    """)
    List<GastoEntity> findByUsuarioIdAndMesAndAnio(
            @Param("usuarioId") Long usuarioId,
            @Param("mes") int mes,
            @Param("anio") int anio);

    // Suma total de gastos de un usuario en un mes y año
    @Query("""
        SELECT COALESCE(SUM(g.monto), 0) FROM GastoEntity g
        WHERE g.usuario.id = :usuarioId
        AND MONTH(g.fecha) = :mes
        AND YEAR(g.fecha) = :anio
    """)
    BigDecimal sumMontoByUsuarioIdAndMesAndAnio(
            @Param("usuarioId") Long usuarioId,
            @Param("mes") int mes,
            @Param("anio") int anio);

    // Suma de gastos por categoría en un mes y año (para comparar con presupuesto)
    @Query("""
        SELECT COALESCE(SUM(g.monto), 0) FROM GastoEntity g
        WHERE g.usuario.id = :usuarioId
        AND g.categoria.id = :categoriaId
        AND MONTH(g.fecha) = :mes
        AND YEAR(g.fecha) = :anio
    """)
    BigDecimal sumMontoByCategoriaAndMesAndAnio(
            @Param("usuarioId") Long usuarioId,
            @Param("categoriaId") Long categoriaId,
            @Param("mes") int mes,
            @Param("anio") int anio);

    // --- 1. Total de gastos del mes/año actual para un usuario ---
    @Query("""
        SELECT COALESCE(SUM(g.monto), 0)
        FROM GastoEntity g
        WHERE g.usuario.id = :usuarioId
          AND MONTH(g.fecha) = :mes
          AND YEAR(g.fecha)  = :anio
    """)
    BigDecimal sumByUsuarioAndMesAnio(@Param("usuarioId") Long usuarioId,
                                      @Param("mes")       int mes,
                                      @Param("anio")      int anio);

    // --- 2. Total gastado por categoría (mes/año) para la gráfica circular ---
    //    Retorna Object[]: [categoriaId, categoriaNombre, totalGastado]
    @Query("""
        SELECT g.categoria.id,
               g.categoria.nombre,
               COALESCE(SUM(g.monto), 0)
        FROM GastoEntity g
        WHERE g.usuario.id = :usuarioId
          AND MONTH(g.fecha) = :mes
          AND YEAR(g.fecha)  = :anio
          AND g.categoria IS NOT NULL
        GROUP BY g.categoria.id, g.categoria.nombre
        ORDER BY SUM(g.monto) DESC
    """)
    List<Object[]> sumByCategoria(@Param("usuarioId") Long usuarioId,
                                  @Param("mes")       int mes,
                                  @Param("anio")      int anio);

    // --- 3. Total gastado por categoría en un mes/año (para cruzar con presupuesto) ---
    @Query("""
        SELECT COALESCE(SUM(g.monto), 0)
        FROM GastoEntity g
        WHERE g.usuario.id   = :usuarioId
          AND g.categoria.id = :categoriaId
          AND MONTH(g.fecha) = :mes
          AND YEAR(g.fecha)  = :anio
    """)
    BigDecimal sumByCategoriaAndMesAnio(@Param("usuarioId")   Long usuarioId,
                                        @Param("categoriaId") Long categoriaId,
                                        @Param("mes")         int mes,
                                        @Param("anio")        int anio);


    @Query("""
    SELECT g FROM GastoEntity g
    WHERE g.usuario.id = :uid
    AND MONTH(g.fecha) = :mes AND YEAR(g.fecha) = :anio
    ORDER BY g.fecha DESC
""")
    List<GastoEntity> findByUsuarioIdAndMesAndAnioOrderByFechaDesc(
            @Param("uid") Long uid,
            @Param("mes") int mes,
            @Param("anio") int anio);


    @Query("""
    SELECT DAY(g.fecha), SUM(g.monto)
    FROM GastoEntity g
    WHERE g.usuario.id = :uid
    AND MONTH(g.fecha) = :mes AND YEAR(g.fecha) = :anio
    GROUP BY DAY(g.fecha)
    ORDER BY DAY(g.fecha)
""")
    List<Object[]> sumPorDia(
            @Param("uid") Long uid,
            @Param("mes") int mes,
            @Param("anio") int anio);
}
