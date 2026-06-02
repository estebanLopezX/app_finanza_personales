package com.usta.finanzas.models.daos;

import com.usta.finanzas.entities.NotificacionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificacionDao extends JpaRepository<NotificacionEntity, Long> {

    // Todas las notificaciones de un usuario, más recientes primero
    List<NotificacionEntity> findByUsuarioIdOrderByFechaCreacionDesc(Long usuarioId);

    // Solo las notificaciones no leídas
    List<NotificacionEntity> findByUsuarioIdAndLeidaFalseOrderByFechaCreacionDesc(Long usuarioId);

    // Contar notificaciones no leídas (para el badge del menú)
    long countByUsuarioIdAndLeidaFalse(Long usuarioId);
}
