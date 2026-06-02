package com.usta.finanzas.models.services;


import com.usta.finanzas.entities.CategoriaEntity;

import java.util.List;
import java.util.Optional;

public interface CategoriaService {
    List<CategoriaEntity> listByUsuario(Long usuarioId);
    List<CategoriaEntity> listByUsuarioAndTipo(Long usuarioId, String tipo);
    Optional<CategoriaEntity> findById(Long id);
    CategoriaEntity save(CategoriaEntity categoria);
    void delete(Long id);
    boolean existsByUsuarioAndNombreAndTipo(Long usuarioId, String nombre, String tipo);
}
