package com.usta.finanzas.models.services;


import com.usta.finanzas.entities.AporteMetaEntity;
import com.usta.finanzas.models.daos.AporteMetaDao;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class AporteMetaServiceImpl implements AporteMetaService {

    private final AporteMetaDao aporteMetaDao;

    public AporteMetaServiceImpl(AporteMetaDao aporteMetaDao) {
        this.aporteMetaDao = aporteMetaDao;
    }

    @Override
    public List<AporteMetaEntity> listByMeta(Long metaId) {
        return aporteMetaDao.findByMetaIdOrderByFechaDesc(metaId);
    }

    @Override
    public Optional<AporteMetaEntity> findById(Long id) {
        return aporteMetaDao.findById(id);
    }

    @Override
    public AporteMetaEntity save(AporteMetaEntity aporte) {
        return aporteMetaDao.save(aporte);
    }

    @Override
    public void delete(Long id) {
        aporteMetaDao.deleteById(id);
    }
}
