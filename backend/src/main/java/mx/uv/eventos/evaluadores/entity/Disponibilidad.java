package mx.uv.eventos.evaluadores.entity;

import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "disponibilidad")
public class Disponibilidad {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_disponibilidad")
    private Integer idDisponibilidad;

    @Column(name = "id_evaluador", nullable = false)
    private Integer idEvaluador;

    @Column(name = "fecha_inicio", nullable = false)
    private LocalDate fechaInicio;

    @Column(name = "fecha_fin", nullable = false)
    private LocalDate fechaFin;

    @Column(name = "disponible", nullable = false)
    private boolean disponible = true;

    public Disponibilidad() {
    }

    public Disponibilidad(Integer idEvaluador, LocalDate fechaInicio, LocalDate fechaFin, boolean disponible) {
        this.idEvaluador = idEvaluador;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.disponible = disponible;
    }

    public Integer getIdDisponibilidad() {
        return idDisponibilidad;
    }

    public Integer getIdEvaluador() {
        return idEvaluador;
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
