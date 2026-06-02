package com.usta.finanzas.models.dtos;

import java.math.BigDecimal;

public class ResumenFinancieroDTO {

    private BigDecimal totalIngresos;
    private BigDecimal totalGastos;
    private BigDecimal balance;
    private Double variacionPorcentaje; // vs mes anterior (puede ser negativo)

    public ResumenFinancieroDTO() {}

    public ResumenFinancieroDTO(BigDecimal totalIngresos,
                                BigDecimal totalGastos,
                                BigDecimal balance,
                                Double variacionPorcentaje) {
        this.totalIngresos = totalIngresos;
        this.totalGastos   = totalGastos;
        this.balance       = balance;
        this.variacionPorcentaje = variacionPorcentaje;
    }

    // Getters y Setters
    public BigDecimal getTotalIngresos()        { return totalIngresos; }
    public void setTotalIngresos(BigDecimal v)  { this.totalIngresos = v; }

    public BigDecimal getTotalGastos()          { return totalGastos; }
    public void setTotalGastos(BigDecimal v)    { this.totalGastos = v; }

    public BigDecimal getBalance()              { return balance; }
    public void setBalance(BigDecimal v)        { this.balance = v; }

    public Double getVariacionPorcentaje()      { return variacionPorcentaje; }
    public void setVariacionPorcentaje(Double v){ this.variacionPorcentaje = v; }
}
