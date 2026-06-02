package com.usta.finanzas.models.services;


import com.usta.finanzas.entities.IngresoEntity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface IngresoService {
    List<IngresoEntity> listByUsuario(Long usuarioId);
    List<IngresoEntity> listByUsuarioAndFecha(Long usuarioId, LocalDate desde, LocalDate hasta);
    List<IngresoEntity> listByUsuarioAndMes(Long usuarioId, int mes, int anio);
    List<IngresoEntity> listByUsuarioAndCategoria(Long usuarioId, Long categoriaId);
    Optional<IngresoEntity> findById(Long id);
    IngresoEntity save(IngresoEntity ingreso);
    void delete(Long id);
    BigDecimal sumTotalByMes(Long usuarioId, int mes, int anio);
}
