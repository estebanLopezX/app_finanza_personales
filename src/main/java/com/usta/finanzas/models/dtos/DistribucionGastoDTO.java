package com.usta.finanzas.models.dtos;

import java.math.BigDecimal;

public class DistribucionGastoDTO {

    private Long   categoriaId;
    private String categoriaNombre;
    private BigDecimal totalGastado;
    private Double porcentaje;
    private String color; // hex desde paleta fija

    public DistribucionGastoDTO() {}

    public DistribucionGastoDTO(Long categoriaId,
                                String categoriaNombre,
                                BigDecimal totalGastado,
                                Double porcentaje,
                                String color) {
        this.categoriaId     = categoriaId;
        this.categoriaNombre = categoriaNombre;
        this.totalGastado    = totalGastado;
        this.porcentaje      = porcentaje;
        this.color           = color;
    }

    // Getters y Setters
    public Long   getCategoriaId()              { return categoriaId; }
    public void   setCategoriaId(Long v)        { this.categoriaId = v; }

    public String getCategoriaNombre()          { return categoriaNombre; }
    public void   setCategoriaNombre(String v)  { this.categoriaNombre = v; }

    public BigDecimal getTotalGastado()         { return totalGastado; }
    public void setTotalGastado(BigDecimal v)   { this.totalGastado = v; }

    public Double getPorcentaje()               { return porcentaje; }
    public void   setPorcentaje(Double v)       { this.porcentaje = v; }

    public String getColor()                    { return color; }
    public void   setColor(String v)            { this.color = v; }
}