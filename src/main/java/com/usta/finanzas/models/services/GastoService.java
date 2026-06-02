package com.usta.finanzas.models.services;


import com.usta.finanzas.entities.GastoEntity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface GastoService {
    List<GastoEntity> listByUsuario(Long usuarioId);
    List<GastoEntity> listByUsuarioAndFecha(Long usuarioId, LocalDate desde, LocalDate hasta);
    List<GastoEntity> listByUsuarioAndMes(Long usuarioId, int mes, int anio);
    List<GastoEntity> listByUsuarioAndCategoria(Long usuarioId, Long categoriaId);
    Optional<GastoEntity> findById(Long id);
    GastoEntity save(GastoEntity gasto);
    void delete(Long id);

}
