package com.usta.finanzas.models.services;


import com.usta.finanzas.entities.ConfiguracionEntity;

import java.util.Optional;

public interface ConfiguracionService {
    Optional<ConfiguracionEntity> findByUsuario(Long usuarioId);
    ConfiguracionEntity save(ConfiguracionEntity configuracion);
    ConfiguracionEntity crearConfiguracionPorDefecto(Long usuarioId);
}
