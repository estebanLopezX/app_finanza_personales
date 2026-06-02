package com.usta.finanzas.models.daos;
import com.usta.finanzas.entities.PresupuestoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PresupuestoDao extends JpaRepository<PresupuestoEntity, Long> {

    // --- Todos los presupuestos del usuario para el mes/año ---
    List<PresupuestoEntity> findByUsuarioIdAndMesAndAnio(Long usuarioId,
                                                         int mes,
                                                         int anio);

    // --- Verificar si ya existe un presupuesto para esa categoría/mes/año ---
    boolean existsByUsuarioIdAndCategoriaIdAndMesAndAnio(Long usuarioId,
                                                         Long categoriaId,
                                                         int mes,
                                                         int anio);
}

