package com.usta.finanzas.models.services;


import com.usta.finanzas.entities.NotificacionEntity;

import java.util.List;
import java.util.Optional;

public interface NotificacionService {
    List<NotificacionEntity> listByUsuario(Long usuarioId);
    List<NotificacionEntity> listNoLeidasByUsuario(Long usuarioId);
    Optional<NotificacionEntity> findById(Long id);
    NotificacionEntity save(NotificacionEntity notificacion);
    void marcarComoLeida(Long id);
    void marcarTodasComoLeidas(Long usuarioId);
    void delete(Long id);
    long countNoLeidas(Long usuarioId);
}
