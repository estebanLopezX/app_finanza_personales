package com.usta.finanzas.models.services;


import com.usta.finanzas.entities.UsuarioEntity;
import com.usta.finanzas.models.daos.UsuarioDao;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UsuarioServiceImpl implements UsuarioService {

    private final UsuarioDao usuarioDao;

    public UsuarioServiceImpl(UsuarioDao usuarioDao) {
        this.usuarioDao = usuarioDao;
    }

    @Override
    public List<UsuarioEntity> listAll() {
        return usuarioDao.findAll();
    }

    @Override
    public Optional<UsuarioEntity> findById(Long id) {
        return usuarioDao.findById(id);
    }

    @Override
    public Optional<UsuarioEntity> findByEmail(String email) {
        return usuarioDao.findByEmail(email);
    }

    @Override
    public UsuarioEntity save(UsuarioEntity usuario) {
        return usuarioDao.save(usuario);
    }

    @Override
    public void delete(Long id) {
        usuarioDao.deleteById(id);
    }

    @Override
    public boolean existsByEmail(String email) {
        return usuarioDao.existsByEmail(email);
    }
}
