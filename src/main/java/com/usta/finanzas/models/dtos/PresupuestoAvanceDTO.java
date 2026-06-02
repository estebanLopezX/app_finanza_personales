
// =====================================================
// DTO: PresupuestoAvanceDTO
// =====================================================
package com.usta.finanzas.models.dtos;

import java.math.BigDecimal;

public class PresupuestoAvanceDTO {

    private Long   presupuestoId;
    private Long   categoriaId;
    private String categoriaNombre;
    private String icono;          // emoji para mostrar al lado del nombre

    private BigDecimal montoLimite;
    private BigDecimal montoGastado;
    private Double     porcentajeUsado;   // 0-100+ (puede superar 100)
    private Integer    alertaPorcentaje;  // umbral configurado (ej. 80)

    public PresupuestoAvanceDTO() {}

    // Getters y Setters
    public Long   getPresupuestoId()              { return presupuestoId; }
    public void   setPresupuestoId(Long v)        { this.presupuestoId = v; }

    public Long   getCategoriaId()                { return categoriaId; }
    public void   setCategoriaId(Long v)          { this.categoriaId = v; }

    public String getCategoriaNombre()            { return categoriaNombre; }
    public void   setCategoriaNombre(String v)    { this.categoriaNombre = v; }

    public String getIcono()                      { return icono; }
    public void   setIcono(String v)              { this.icono = v; }

    public BigDecimal getMontoLimite()            { return montoLimite; }
    public void setMontoLimite(BigDecimal v)      { this.montoLimite = v; }

    public BigDecimal getMontoGastado()           { return montoGastado; }
    public void setMontoGastado(BigDecimal v)     { this.montoGastado = v; }

    public Double  getPorcentajeUsado()           { return porcentajeUsado; }
    public void    setPorcentajeUsado(Double v)   { this.porcentajeUsado = v; }

    public Integer getAlertaPorcentaje()          { return alertaPorcentaje; }
    public void    setAlertaPorcentaje(Integer v) { this.alertaPorcentaje = v; }
}