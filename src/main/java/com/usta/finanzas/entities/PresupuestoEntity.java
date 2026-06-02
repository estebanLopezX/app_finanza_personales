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
    name = "presupuestos",
    uniqueConstraints = @UniqueConstraint(
        name = "uq_presupuesto_usuario_categoria_mes_anio",
        columnNames = {"usuario_id", "categoria_id", "mes", "anio"}
    )
)
public class PresupuestoEntity implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private UsuarioEntity usuario;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "categoria_id", nullable = false)
    private CategoriaEntity categoria;

    @NotNull
    @DecimalMin(value = "0.01", message = "El monto límite debe ser mayor a 0")
    @Digits(integer = 10, fraction = 2)
    @Column(name = "monto_limite", precision = 12, scale = 2, nullable = false)
    private BigDecimal montoLimite;

    @NotNull
    @Min(value = 1, message = "El mes debe ser entre 1 y 12")
    @Max(value = 12, message = "El mes debe ser entre 1 y 12")
    @Column(name = "mes", nullable = false)
    private Integer mes;

    @NotNull
    @Min(value = 2020, message = "El año debe ser 2020 o posterior")
    @Column(name = "anio", nullable = false)
    private Integer anio;

    @Min(value = 1)
    @Max(value = 100)
    @Column(name = "alerta_porcentaje", nullable = false)
    private Integer alertaPorcentaje = 80;

    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private LocalDateTime fechaCreacion = LocalDateTime.now();

    public PresupuestoEntity() {}
}
