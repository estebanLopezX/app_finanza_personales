package com.usta.finanzas.models.services;



import com.usta.finanzas.entities.PresupuestoEntity;

import java.util.List;
import java.util.Optional;

public interface PresupuestoService {
    Optional<PresupuestoEntity> findById(Long id);
    PresupuestoEntity save(PresupuestoEntity presupuesto);
    void delete(Long id);
}
