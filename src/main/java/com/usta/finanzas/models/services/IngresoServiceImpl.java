package com.usta.finanzas.models.services;



import com.usta.finanzas.entities.IngresoEntity;
import com.usta.finanzas.models.daos.IngresoDao;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class IngresoServiceImpl implements IngresoService {

    private final IngresoDao ingresoDao;

    public IngresoServiceImpl(IngresoDao ingresoDao) {
        this.ingresoDao = ingresoDao;
    }

    @Override
    public List<IngresoEntity> listByUsuario(Long usuarioId) {
        return ingresoDao.findByUsuarioIdOrderByFechaDesc(usuarioId);
    }

    @Override
    public List<IngresoEntity> listByUsuarioAndFecha(Long usuarioId, LocalDate desde, LocalDate hasta) {
        return ingresoDao.findByUsuarioIdAndFechaBetweenOrderByFechaDesc(usuarioId, desde, hasta);
    }

    @Override
    public List<IngresoEntity> listByUsuarioAndMes(Long usuarioId, int mes, int anio) {
        return ingresoDao.findByUsuarioIdAndMesAndAnio(usuarioId, mes, anio);
    }

    @Override
    public List<IngresoEntity> listByUsuarioAndCategoria(Long usuarioId, Long categoriaId) {
        return ingresoDao.findByUsuarioIdAndCategoriaId(usuarioId, categoriaId);
    }

    @Override
    public Optional<IngresoEntity> findById(Long id) {
        return ingresoDao.findById(id);
    }

    @Override
    public IngresoEntity save(IngresoEntity ingreso) {
        return ingresoDao.save(ingreso);
    }

    @Override
    public void delete(Long id) {
        ingresoDao.deleteById(id);
    }

    @Override
    public BigDecimal sumTotalByMes(Long usuarioId, int mes, int anio) {
        return ingresoDao.sumMontoByUsuarioIdAndMesAndAnio(usuarioId, mes, anio);
    }
}
