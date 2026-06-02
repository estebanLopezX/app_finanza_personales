package com.usta.finanzas.models.services;


import com.usta.finanzas.entities.PresupuestoEntity;
import com.usta.finanzas.models.daos.PresupuestoDao;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class PresupuestoServiceImpl implements PresupuestoService {

    private final PresupuestoDao presupuestoDao;

    public PresupuestoServiceImpl(PresupuestoDao presupuestoDao) {
        this.presupuestoDao = presupuestoDao;
    }

    @Override
    public Optional<PresupuestoEntity> findById(Long id) {
        return presupuestoDao.findById(id);
    }


    @Override
    public PresupuestoEntity save(PresupuestoEntity presupuesto) {
        if (presupuestoDao.existsByUsuarioIdAndCategoriaIdAndMesAndAnio(
                presupuesto.getUsuario().getId(),
                presupuesto.getCategoria().getId(),
                presupuesto.getMes(),
                presupuesto.getAnio())) {
            throw new RuntimeException("Ya existe un presupuesto para esa categoría en ese mes y año");
        }
        return presupuestoDao.save(presupuesto);
    }

    @Override
    public void delete(Long id) {
        presupuestoDao.deleteById(id);
    }


}
