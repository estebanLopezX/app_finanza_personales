package com.usta.finanzas.models.daos;

import com.usta.finanzas.entities.AporteMetaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface AporteMetaDao extends JpaRepository<AporteMetaEntity, Long> {

    // Aportes de una meta ordenados por fecha descendente (para historial)
    List<AporteMetaEntity> findByMetaIdOrderByFechaDesc(Long metaId);

    // Aportes de una meta ordenados por fecha ascendente (para evolución acumulada)
    List<AporteMetaEntity> findByMetaIdOrderByFechaAsc(Long metaId);

    // Fechas distintas en que el usuario hizo al menos un aporte (racha)
    @Query("""
        SELECT DISTINCT a.fecha
        FROM AporteMetaEntity a
        WHERE a.meta.usuario.id = :usuarioId
        ORDER BY a.fecha DESC
    """)
    List<LocalDate> findFechasDistintasByUsuario(@Param("usuarioId") Long usuarioId);

    // Conteo de aportes por día para el calendario tipo GitHub
    @Query("""
        SELECT a.fecha, COUNT(a)
        FROM AporteMetaEntity a
        WHERE a.meta.usuario.id = :usuarioId
          AND a.fecha >= :desde
        GROUP BY a.fecha
        ORDER BY a.fecha ASC
    """)
    List<Object[]> countAportesPorDia(@Param("usuarioId") Long usuarioId,
                                      @Param("desde") LocalDate desde);
}