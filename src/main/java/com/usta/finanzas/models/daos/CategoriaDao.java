package com.usta.finanzas.models.daos;

import com.usta.finanzas.entities.CategoriaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CategoriaDao extends JpaRepository<CategoriaEntity, Long> {

    // Todas las categorías de un usuario
    List<CategoriaEntity> findByUsuarioId(Long usuarioId);

    // Categorías de un usuario filtradas por tipo ("gasto" o "ingreso")
    List<CategoriaEntity> findByUsuarioIdAndTipo(Long usuarioId, String tipo);

    // Verificar si ya existe una categoría con ese nombre y tipo para el usuario
    boolean existsByUsuarioIdAndNombreAndTipo(Long usuarioId, String nombre, String tipo);

    // Buscar una categoría específica por usuario, nombre y tipo
    Optional<CategoriaEntity> findByUsuarioIdAndNombreAndTipo(Long usuarioId, String nombre, String tipo);

    List<CategoriaEntity> findByTipo(String tipo);

}
