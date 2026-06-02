package com.usta.finanzas.models.services;


import com.usta.finanzas.entities.HistorialFinancieroEntity;
import com.usta.finanzas.entities.UsuarioEntity;
import com.usta.finanzas.models.daos.GastoDao;
import com.usta.finanzas.models.daos.HistorialFinancieroDao;
import com.usta.finanzas.models.daos.IngresoDao;
import com.usta.finanzas.models.daos.UsuarioDao;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
public class HistorialFinancieroServiceImpl implements HistorialFinancieroService {

    private final HistorialFinancieroDao historialDao;
    private final IngresoDao ingresoDao;
    private final GastoDao gastoDao;
    private final UsuarioDao usuarioDao;

    public HistorialFinancieroServiceImpl(HistorialFinancieroDao historialDao,
                                          IngresoDao ingresoDao,
                                          GastoDao gastoDao,
                                          UsuarioDao usuarioDao) {
        this.historialDao = historialDao;
        this.ingresoDao = ingresoDao;
        this.gastoDao = gastoDao;
        this.usuarioDao = usuarioDao;
    }

    @Override
    public List<HistorialFinancieroEntity> listByUsuario(Long usuarioId) {
        return historialDao.findByUsuarioIdOrderByAnioDescMesDesc(usuarioId);
    }

    @Override
    public List<HistorialFinancieroEntity> listUltimosSeisMeses(Long usuarioId) {
        return historialDao.findTop6ByUsuarioIdOrderByAnioDescMesDesc(usuarioId);
    }

    @Override
    public Optional<HistorialFinancieroEntity> findByUsuarioAndMes(Long usuarioId, int mes, int anio) {
        return historialDao.findByUsuarioIdAndMesAndAnio(usuarioId, mes, anio);
    }

    @Override
    public HistorialFinancieroEntity save(HistorialFinancieroEntity historial) {
        return historialDao.save(historial);
    }

    @Override
    @Transactional
    public HistorialFinancieroEntity actualizarOCrear(Long usuarioId, int mes, int anio) {
        UsuarioEntity usuario = usuarioDao.findById(usuarioId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        // Calcular totales del mes directamente desde ingresos y gastos
        BigDecimal totalIngresos = ingresoDao.sumMontoByUsuarioIdAndMesAndAnio(usuarioId, mes, anio);
        BigDecimal totalGastos = gastoDao.sumMontoByUsuarioIdAndMesAndAnio(usuarioId, mes, anio);
        BigDecimal balance = totalIngresos.subtract(totalGastos);

        // Buscar si ya existe el registro o crear uno nuevo
        HistorialFinancieroEntity historial = historialDao
                .findByUsuarioIdAndMesAndAnio(usuarioId, mes, anio)
                .orElse(new HistorialFinancieroEntity());

        historial.setUsuario(usuario);
        historial.setMes(mes);
        historial.setAnio(anio);
        historial.setTotalIngresos(totalIngresos);
        historial.setTotalGastos(totalGastos);
        historial.setBalance(balance);

        return historialDao.save(historial);
    }
}
