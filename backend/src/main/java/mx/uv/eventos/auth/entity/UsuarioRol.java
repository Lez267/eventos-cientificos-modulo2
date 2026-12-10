package mx.uv.eventos.auth.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "usuario_rol")
public class UsuarioRol {

    @EmbeddedId
    private UsuarioRolId id;

    @ManyToOne(fetch = FetchType.EAGER)
    @MapsId("idRol")
    @JoinColumn(name = "id_rol", nullable = false)
    private Rol rol;

    @Column(name = "fecha_asignacion", nullable = false)
    private LocalDateTime fechaAsignacion;

    public UsuarioRol() {
    }

    public UsuarioRol(Integer idUsuario, Rol rol) {
        this.id = new UsuarioRolId(idUsuario, rol.getIdRol());
        this.rol = rol;
        this.fechaAsignacion = LocalDateTime.now();
    }

    public UsuarioRolId getId() {
        return id;
    }

    public Rol getRol() {
        return rol;
    }

    public LocalDateTime getFechaAsignacion() {
        return fechaAsignacion;
    }
}
