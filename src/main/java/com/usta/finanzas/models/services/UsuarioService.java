package com.usta.finanzas.models.services;



import com.usta.finanzas.entities.UsuarioEntity;

import java.util.List;
import java.util.Optional;

public interface UsuarioService {
    List<UsuarioEntity> listAll();
    Optional<UsuarioEntity> findById(Long id);
    Optional<UsuarioEntity> findByEmail(String email);
    UsuarioEntity save(UsuarioEntity usuario);
    void delete(Long id);
    boolean existsByEmail(String email);
}
