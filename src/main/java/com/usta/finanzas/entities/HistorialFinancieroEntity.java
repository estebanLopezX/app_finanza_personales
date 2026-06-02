package com.usta.finanzas.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Entity
@Table(
    name = "historial_financiero",
    uniqueConstraints = @UniqueConstraint(
        name = "uq_historial_usuario_mes_anio",
        columnNames = {"usuario_id", "mes", "anio"}
    )
)
public class HistorialFinancieroEntity implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private UsuarioEntity usuario;

    @DecimalMin(value = "0.00", message = "El total de ingresos no puede ser negativo")
    @Digits(integer = 10, fraction = 2)
    @Column(name = "total_ingresos", precision = 12, scale = 2, nullable = false)
    private BigDecimal totalIngresos = BigDecimal.ZERO;

    @DecimalMin(value = "0.00", message = "El total de gastos no puede ser negativo")
    @Digits(integer = 10, fraction = 2)
    @Column(name = "total_gastos", precision = 12, scale = 2, nullable = false)
    private BigDecimal totalGastos = BigDecimal.ZERO;

    @Digits(integer = 10, fraction = 2)
    @Column(name = "balance", precision = 12, scale = 2, nullable = false)
    private BigDecimal balance = BigDecimal.ZERO;

    @NotNull
    @Min(value = 1, message = "El mes debe ser entre 1 y 12")
    @Max(value = 12, message = "El mes debe ser entre 1 y 12")
    @Column(name = "mes", nullable = false)
    private Integer mes;

    @NotNull
    @Min(value = 2020, message = "El año debe ser 2020 o posterior")
    @Column(name = "anio", nullable = false)
    private Integer anio;

    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private LocalDateTime fechaCreacion = LocalDateTime.now();

    public HistorialFinancieroEntity() {}
}
