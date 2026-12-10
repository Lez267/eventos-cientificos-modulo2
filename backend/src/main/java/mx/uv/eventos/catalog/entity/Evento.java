package mx.uv.eventos.catalog.entity;

import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "evento")
public class Evento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_evento")
    private Integer idEvento;

    @Column(name = "nombre", nullable = false, length = 200)
    private String nombre;

    @Column(name = "descripcion", columnDefinition = "TEXT")
    private String descripcion;

    @Column(name = "fecha_inicio", nullable = false)
    private LocalDate fechaInicio;

    @Column(name = "fecha_fin", nullable = false)
    private LocalDate fechaFin;

    @Column(name = "fecha_inicio_registro", nullable = false)
    private LocalDate fechaInicioRegistro;

    @Column(name = "fecha_fin_registro", nullable = false)
    private LocalDate fechaFinRegistro;

    @Column(name = "estado", nullable = false, length = 20)
    private String estado;

    public Evento() {
    }

    public Integer getIdEvento() {
        return idEvento;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public LocalDate getFechaFin() {
        return fechaFin;
    }

    public LocalDate getFechaInicioRegistro() {
        return fechaInicioRegistro;
    }

    public LocalDate getFechaFinRegistro() {
        return fechaFinRegistro;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public void setFechaInicioRegistro(LocalDate fechaInicioRegistro) {
        this.fechaInicioRegistro = fechaInicioRegistro;
    }

    public void setFechaFinRegistro(LocalDate fechaFinRegistro) {
        this.fechaFinRegistro = fechaFinRegistro;
    }

    public boolean registroAbiertoHoy() {
        if (!"ACTIVO".equalsIgnoreCase(estado)) {
            return false;
        }
        LocalDate hoy = LocalDate.now();
        return !hoy.isBefore(fechaInicioRegistro) && !hoy.isAfter(fechaFinRegistro);
    }
}
