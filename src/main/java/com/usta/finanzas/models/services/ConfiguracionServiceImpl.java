package com.usta.finanzas.models.services;


import com.usta.finanzas.entities.ConfiguracionEntity;
import com.usta.finanzas.entities.UsuarioEntity;
import com.usta.finanzas.models.daos.ConfiguracionDao;
import com.usta.finanzas.models.daos.UsuarioDao;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class ConfiguracionServiceImpl implements ConfiguracionService {

    private final ConfiguracionDao configuracionDao;
    private final UsuarioDao usuarioDao;

    public ConfiguracionServiceImpl(ConfiguracionDao configuracionDao, UsuarioDao usuarioDao) {
        this.configuracionDao = configuracionDao;
        this.usuarioDao = usuarioDao;
    }

    @Override
    public Optional<ConfiguracionEntity> findByUsuario(Long usuarioId) {
        return configuracionDao.findByUsuarioId(usuarioId);
    }

    @Override
    public ConfiguracionEntity save(ConfiguracionEntity configuracion) {
        return configuracionDao.save(configuracion);
    }

    @Override
    public ConfiguracionEntity crearConfiguracionPorDefecto(Long usuarioId) {
        UsuarioEntity usuario = usuarioDao.findById(usuarioId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        ConfiguracionEntity config = new ConfiguracionEntity();
        config.setUsuario(usuario);
        config.setModoOscuro(true);
        config.setNotificacionesActivas(true);
        config.setFondoPrimario("#0F172A");
        config.setFondoSecundario("#1E293B");

        return configuracionDao.save(config);
    }
}
