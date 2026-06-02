package com.usta.finanzas.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;

@Data
@Entity
@Table(name = "configuraciones")
public class ConfiguracionEntity implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false, unique = true)
    private UsuarioEntity usuario;

    @Column(name = "modo_oscuro", nullable = false)
    private Boolean modoOscuro = true;

    @Column(name = "notificaciones_activas", nullable = false)
    private Boolean notificacionesActivas = true;

    @NotBlank
    @Size(max = 50)
    @Column(name = "fondo_primario", length = 50, nullable = false)
    private String fondoPrimario = "#0F172A";

    @NotBlank
    @Size(max = 50)
    @Column(name = "fondo_secundario", length = 50, nullable = false)
    private String fondoSecundario = "#1E293B";

    public ConfiguracionEntity() {}
}
