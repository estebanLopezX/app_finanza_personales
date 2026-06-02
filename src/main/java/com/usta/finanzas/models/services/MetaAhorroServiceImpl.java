package com.usta.finanzas.models.services;



import com.usta.finanzas.entities.AporteMetaEntity;
import com.usta.finanzas.entities.MetaAhorroEntity;
import com.usta.finanzas.models.daos.AporteMetaDao;
import com.usta.finanzas.models.daos.MetaAhorroDao;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class MetaAhorroServiceImpl implements MetaAhorroService {

    private final MetaAhorroDao metaAhorroDao;
    private final AporteMetaDao aporteMetaDao;

    public MetaAhorroServiceImpl(MetaAhorroDao metaAhorroDao, AporteMetaDao aporteMetaDao) {
        this.metaAhorroDao = metaAhorroDao;
        this.aporteMetaDao = aporteMetaDao;
    }

    @Override
    public List<MetaAhorroEntity> listByUsuario(Long usuarioId) {
        return metaAhorroDao.findByUsuarioIdOrderByFechaCreacionDesc(usuarioId);
    }

    @Override
    public List<MetaAhorroEntity> listActivasByUsuario(Long usuarioId) {
        return metaAhorroDao.findByUsuarioIdAndCompletadaFalseOrderByFechaLimiteAsc(usuarioId);
    }

    @Override
    public List<MetaAhorroEntity> listCompletadasByUsuario(Long usuarioId) {
        return metaAhorroDao.findByUsuarioIdAndCompletadaTrue(usuarioId);
    }

    @Override
    public Optional<MetaAhorroEntity> findById(Long id) {
        return metaAhorroDao.findById(id);
    }

    @Override
    public MetaAhorroEntity save(MetaAhorroEntity meta) {
        return metaAhorroDao.save(meta);
    }

    @Override
    public void delete(Long id) {
        metaAhorroDao.deleteById(id);
    }

    @Override
    @Transactional
    public MetaAhorroEntity agregarAporte(Long metaId, BigDecimal monto, String descripcion) {
        MetaAhorroEntity meta = metaAhorroDao.findById(metaId)
                .orElseThrow(() -> new RuntimeException("Meta de ahorro no encontrada"));

        // Registrar el aporte
        AporteMetaEntity aporte = new AporteMetaEntity();
        aporte.setMeta(meta);
        aporte.setMonto(monto);
        aporte.setDescripcion(descripcion);
        aporte.setFecha(LocalDate.now());
        aporteMetaDao.save(aporte);

        // Actualizar monto actual en la meta
        BigDecimal nuevoMonto = meta.getMontoActual().add(monto);
        meta.setMontoActual(nuevoMonto);

        // Marcar como completada si ya alcanzó el objetivo
        if (nuevoMonto.compareTo(meta.getMontoObjetivo()) >= 0) {
            meta.setCompletada(true);
        }

        return metaAhorroDao.save(meta);
    }
}
