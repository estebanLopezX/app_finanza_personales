package com.usta.finanzas.models.services;



import com.usta.finanzas.entities.MetaAhorroEntity;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface MetaAhorroService {
    List<MetaAhorroEntity> listByUsuario(Long usuarioId);
    List<MetaAhorroEntity> listActivasByUsuario(Long usuarioId);
    List<MetaAhorroEntity> listCompletadasByUsuario(Long usuarioId);
    Optional<MetaAhorroEntity> findById(Long id);
    MetaAhorroEntity save(MetaAhorroEntity meta);
    void delete(Long id);
    MetaAhorroEntity agregarAporte(Long metaId, BigDecimal monto, String descripcion);
}
