package com.usta.finanzas.models.services;


import com.usta.finanzas.entities.GastoEntity;
import com.usta.finanzas.models.daos.GastoDao;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class GastoServiceImpl implements GastoService {

    private final GastoDao gastoDao;

    public GastoServiceImpl(GastoDao gastoDao) {
        this.gastoDao = gastoDao;
    }

    @Override
    public List<GastoEntity> listByUsuario(Long usuarioId) {
        return gastoDao.findByUsuarioIdOrderByFechaDesc(usuarioId);
    }

    @Override
    public List<GastoEntity> listByUsuarioAndFecha(Long usuarioId, LocalDate desde, LocalDate hasta) {
        return gastoDao.findByUsuarioIdAndFechaBetweenOrderByFechaDesc(usuarioId, desde, hasta);
    }

    @Override
    public List<GastoEntity> listByUsuarioAndMes(Long usuarioId, int mes, int anio) {
        return gastoDao.findByUsuarioIdAndMesAndAnio(usuarioId, mes, anio);
    }

    @Override
    public List<GastoEntity> listByUsuarioAndCategoria(Long usuarioId, Long categoriaId) {
        return gastoDao.findByUsuarioIdAndCategoriaId(usuarioId, categoriaId);
    }

    @Override
    public Optional<GastoEntity> findById(Long id) {
        return gastoDao.findById(id);
    }

    @Override
    public GastoEntity save(GastoEntity gasto) {
        return gastoDao.save(gasto);
    }

    @Override
    public void delete(Long id) {
        gastoDao.deleteById(id);
    }


}
