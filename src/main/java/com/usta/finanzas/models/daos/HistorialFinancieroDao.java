package com.usta.finanzas.models.daos;
import com.usta.finanzas.entities.HistorialFinancieroEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface HistorialFinancieroDao extends JpaRepository<HistorialFinancieroEntity, Long> {

    // Historial completo de un usuario ordenado del más reciente
    List<HistorialFinancieroEntity> findByUsuarioIdOrderByAnioDescMesDesc(Long usuarioId);

    // Registro específico de un mes y año
    Optional<HistorialFinancieroEntity> findByUsuarioIdAndMesAndAnio(Long usuarioId, int mes, int anio);

    // Últimos N meses (para gráficas de tendencia)
    List<HistorialFinancieroEntity> findTop6ByUsuarioIdOrderByAnioDescMesDesc(Long usuarioId);

    // Verificar si ya existe registro para ese mes/año
    boolean existsByUsuarioIdAndMesAndAnio(Long usuarioId, int mes, int anio);
}
