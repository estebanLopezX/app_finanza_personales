package com.usta.finanzas.models.daos;

import com.usta.finanzas.entities.AporteMetaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AporteMetaDao extends JpaRepository<AporteMetaEntity, Long> {

    // Todos los aportes de una meta ordenados por fecha descendente
    List<AporteMetaEntity> findByMetaIdOrderByFechaDesc(Long metaId);
}
