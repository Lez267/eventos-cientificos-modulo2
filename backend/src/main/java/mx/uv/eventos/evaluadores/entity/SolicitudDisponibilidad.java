package mx.uv.eventos.evaluadores.entity;

import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "solicitud_disponibilidad")
public class SolicitudDisponibilidad {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_sol_disponibilidad")
    private Integer idSolDisponibilidad;

    @Column(name = "id_solicitud", nullable = false)
    private Integer idSolicitud;

    @Column(name = "fecha_inicio", nullable = false)
    private LocalDate fechaInicio;

    @Column(name = "fecha_fin", nullable = false)
    private LocalDate fechaFin;

    @Column(name = "disponible", nullable = false)
    private boolean disponible = true;

    public SolicitudDisponibilidad() {
    }

    public SolicitudDisponibilidad(Integer idSolicitud, LocalDate fechaInicio, LocalDate fechaFin, boolean disponible) {
        this.idSolicitud = idSolicitud;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.disponible = disponible;
    }

    public Integer getIdSolDisponibilidad() {
        return idSolDisponibilidad;
    }

    public Integer getIdSolicitud() {
        return idSolicitud;
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public LocalDate getFechaFin() {
        return fechaFin;
    }

    public boolean isDisponible() {
        return disponible;
    }
}
