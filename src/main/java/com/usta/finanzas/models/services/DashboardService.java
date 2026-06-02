package com.usta.finanzas.models.services;

import com.usta.finanzas.models.dtos.DistribucionGastoDTO;
import com.usta.finanzas.models.dtos.PresupuestoAvanceDTO;
import com.usta.finanzas.models.dtos.ResumenFinancieroDTO;

import java.util.List;

public interface DashboardService {

    /** Saldo, totales y variación % respecto al mes anterior */
    ResumenFinancieroDTO getResumenMensual(Long usuarioId, int mes, int anio);

    /** Gastos agrupados por categoría con color y porcentaje para el pie chart */
    List<DistribucionGastoDTO> getDistribucionGastos(Long usuarioId, int mes, int anio);

    /** Presupuestos del mes con monto gastado, % de uso y umbral de alerta */
    List<PresupuestoAvanceDTO> getPresupuestosConAvance(Long usuarioId, int mes, int anio);
}
