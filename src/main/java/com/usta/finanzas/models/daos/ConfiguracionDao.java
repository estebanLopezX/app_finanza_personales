package com.usta.finanzas.models.daos;

import com.usta.finanzas.entities.ConfiguracionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ConfiguracionDao extends JpaRepository<ConfiguracionEntity, Long> {

    // Obtener la configuración de un usuario
    Optional<ConfiguracionEntity> findByUsuarioId(Long usuarioId);
}
