package com.usta.finanzas.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@Entity
@Table(name = "metas_ahorro")
public class MetaAhorroEntity implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private UsuarioEntity usuario;

    @NotBlank
    @Size(max = 150)
    @Column(name = "nombre", length = 150, nullable = false)
    private String nombre;

    @Column(name = "descripcion", columnDefinition = "TEXT")
    private String descripcion;

    @NotNull
    @DecimalMin(value = "0.01", message = "El monto objetivo debe ser mayor a 0")
    @Digits(integer = 10, fraction = 2)
    @Column(name = "monto_objetivo", precision = 12, scale = 2, nullable = false)
    private BigDecimal montoObjetivo;

    @DecimalMin(value = "0.00", message = "El monto actual no puede ser negativo")
    @Digits(integer = 10, fraction = 2)
    @Column(name = "monto_actual", precision = 12, scale = 2, nullable = false)
    private BigDecimal montoActual = BigDecimal.ZERO;

    @Column(name = "fecha_limite")
    private LocalDate fechaLimite;

    @Column(name = "completada", nullable = false)
    private Boolean completada = false;

    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private LocalDateTime fechaCreacion = LocalDateTime.now();

    @OneToMany(mappedBy = "meta", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    private List<AporteMetaEntity> aportes = new ArrayList<>();

    public MetaAhorroEntity() {}
}
