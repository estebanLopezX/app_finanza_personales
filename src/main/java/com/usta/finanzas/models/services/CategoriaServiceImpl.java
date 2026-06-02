package com.usta.finanzas.models.services;


import com.usta.finanzas.entities.CategoriaEntity;
import com.usta.finanzas.models.daos.CategoriaDao;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CategoriaServiceImpl implements CategoriaService {

    private final CategoriaDao categoriaDao;

    public CategoriaServiceImpl(CategoriaDao categoriaDao) {
        this.categoriaDao = categoriaDao;
    }

    @Override
    public List<CategoriaEntity> listByUsuario(Long usuarioId) {
        return categoriaDao.findByUsuarioId(usuarioId);
    }

    @Override
    public List<CategoriaEntity> listByUsuarioAndTipo(Long usuarioId, String tipo) {
        return categoriaDao.findByUsuarioIdAndTipo(usuarioId, tipo);
    }

    @Override
    public Optional<CategoriaEntity> findById(Long id) {
        return categoriaDao.findById(id);
    }

    @Override
    public CategoriaEntity save(CategoriaEntity categoria) {
        if (categoriaDao.existsByUsuarioIdAndNombreAndTipo(
                categoria.getUsuario().getId(),
                categoria.getNombre(),
                categoria.getTipo())) {
            throw new RuntimeException("Ya existe una categoría con ese nombre y tipo para este usuario");
        }
        return categoriaDao.save(categoria);
    }

    @Override
    public void delete(Long id) {
        categoriaDao.deleteById(id);
    }

    @Override
    public boolean existsByUsuarioAndNombreAndTipo(Long usuarioId, String nombre, String tipo) {
        return categoriaDao.existsByUsuarioIdAndNombreAndTipo(usuarioId, nombre, tipo);
    }
}
