package com.usta.finanzas.models.services;

import com.usta.finanzas.entities.AporteMetaEntity;

import java.util.List;
import java.util.Optional;

public interface AporteMetaService {
    List<AporteMetaEntity> listByMeta(Long metaId);
    Optional<AporteMetaEntity> findById(Long id);
    AporteMetaEntity save(AporteMetaEntity aporte);
    void delete(Long id);
}
