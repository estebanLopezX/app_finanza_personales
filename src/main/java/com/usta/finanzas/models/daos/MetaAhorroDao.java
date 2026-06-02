package com.usta.finanzas.models.daos;
import com.usta.finanzas.entities.MetaAhorroEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MetaAhorroDao extends JpaRepository<MetaAhorroEntity, Long> {

    // Todas las metas de un usuario
    List<MetaAhorroEntity> findByUsuarioIdOrderByFechaCreacionDesc(Long usuarioId);

    // Metas activas (no completadas) de un usuario
    List<MetaAhorroEntity> findByUsuarioIdAndCompletadaFalseOrderByFechaLimiteAsc(Long usuarioId);

    // Metas completadas de un usuario
    List<MetaAhorroEntity> findByUsuarioIdAndCompletadaTrue(Long usuarioId);
}
