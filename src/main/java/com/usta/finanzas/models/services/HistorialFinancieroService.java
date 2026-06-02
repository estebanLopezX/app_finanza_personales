package com.usta.finanzas.models.services;

import com.usta.finanzas.entities.HistorialFinancieroEntity;

import java.util.List;
import java.util.Optional;

public interface HistorialFinancieroService {
    List<HistorialFinancieroEntity> listByUsuario(Long usuarioId);
    List<HistorialFinancieroEntity> listUltimosSeisMeses(Long usuarioId);
    Optional<HistorialFinancieroEntity> findByUsuarioAndMes(Long usuarioId, int mes, int anio);
    HistorialFinancieroEntity save(HistorialFinancieroEntity historial);
    HistorialFinancieroEntity actualizarOCrear(Long usuarioId, int mes, int anio);
}
