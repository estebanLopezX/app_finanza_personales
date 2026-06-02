package com.usta.finanzas.models.services;



import com.usta.finanzas.entities.NotificacionEntity;
import com.usta.finanzas.models.daos.NotificacionDao;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class NotificacionServiceImpl implements NotificacionService {

    private final NotificacionDao notificacionDao;

    public NotificacionServiceImpl(NotificacionDao notificacionDao) {
        this.notificacionDao = notificacionDao;
    }

    @Override
    public List<NotificacionEntity> listByUsuario(Long usuarioId) {
        return notificacionDao.findByUsuarioIdOrderByFechaCreacionDesc(usuarioId);
    }

    @Override
    public List<NotificacionEntity> listNoLeidasByUsuario(Long usuarioId) {
        return notificacionDao.findByUsuarioIdAndLeidaFalseOrderByFechaCreacionDesc(usuarioId);
    }

    @Override
    public Optional<NotificacionEntity> findById(Long id) {
        return notificacionDao.findById(id);
    }

    @Override
    public NotificacionEntity save(NotificacionEntity notificacion) {
        return notificacionDao.save(notificacion);
    }

    @Override
    @Transactional
    public void marcarComoLeida(Long id) {
        NotificacionEntity notificacion = notificacionDao.findById(id)
                .orElseThrow(() -> new RuntimeException("Notificación no encontrada"));
        notificacion.setLeida(true);
        notificacionDao.save(notificacion);
    }

    @Override
    @Transactional
    public void marcarTodasComoLeidas(Long usuarioId) {
        List<NotificacionEntity> noLeidas = notificacionDao
                .findByUsuarioIdAndLeidaFalseOrderByFechaCreacionDesc(usuarioId);
        noLeidas.forEach(n -> n.setLeida(true));
        notificacionDao.saveAll(noLeidas);
    }

    @Override
    public void delete(Long id) {
        notificacionDao.deleteById(id);
    }

    @Override
    public long countNoLeidas(Long usuarioId) {
        return notificacionDao.countByUsuarioIdAndLeidaFalse(usuarioId);
    }
}
