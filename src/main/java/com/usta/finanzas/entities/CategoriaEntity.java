package com.usta.finanzas.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@Entity
@Table(
    name = "categorias",
    uniqueConstraints = @UniqueConstraint(
        name = "uq_categoria_usuario_nombre_tipo",
        columnNames = {"usuario_id", "nombre", "tipo"}
    )
)
public class CategoriaEntity implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private UsuarioEntity usuario;

    @NotBlank
    @Size(max = 100)
    @Column(name = "nombre", length = 100, nullable = false)
    private String nombre;

    @NotBlank
    @Pattern(regexp = "^(gasto|ingreso)$", message = "El tipo debe ser 'gasto' o 'ingreso'")
    @Column(name = "tipo", length = 20, nullable = false)
    private String tipo;

    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private LocalDateTime fechaCreacion = LocalDateTime.now();

    // Relaciones inversas
    @OneToMany(mappedBy = "categoria", fetch = FetchType.LAZY)
    private List<IngresoEntity> ingresos = new ArrayList<>();

    @OneToMany(mappedBy = "categoria", fetch = FetchType.LAZY)
    private List<GastoEntity> gastos = new ArrayList<>();

    @OneToMany(mappedBy = "categoria", fetch = FetchType.LAZY)
    private List<PresupuestoEntity> presupuestos = new ArrayList<>();

    public CategoriaEntity() {}
}
