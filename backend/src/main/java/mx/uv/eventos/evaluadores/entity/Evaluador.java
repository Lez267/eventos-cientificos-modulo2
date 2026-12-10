package mx.uv.eventos.evaluadores.entity;

import jakarta.persistence.*;
import mx.uv.eventos.auth.entity.Usuario;

import java.time.LocalDateTime;

@Entity
@Table(name = "evaluadores")
public class Evaluador {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_evaluador")
    private Integer idEvaluador;

    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_usuario", nullable = false, unique = true)
    private Usuario usuario;

    @Column(name = "institucion", nullable = false, length = 180)
    private String institucion;

    @Column(name = "grado_academico", nullable = false, length = 120)
    private String gradoAcademico;

    @Column(name = "areas_formacion", nullable = false, length = 120)
    private String areasFormacion;

    @Column(name = "linea_investigacion", nullable = false, length = 200)
    private String lineaInvestigacion;

    @Column(name = "perfil_academico", nullable = false, columnDefinition = "TEXT")
    private String perfilAcademico;

    @Column(name = "fecha_autorizacion", nullable = false)
    private LocalDateTime fechaAutorizacion;

    @Column(name = "activo", nullable = false)
    private boolean activo = true;

    public Evaluador() {
    }

    public Integer getIdEvaluador() {
        return idEvaluador;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public String getInstitucion() {
        return institucion;
    }

    public void setInstitucion(String institucion) {
        this.institucion = institucion;
    }

    public String getGradoAcademico() {
        return gradoAcademico;
    }

    public void setGradoAcademico(String gradoAcademico) {
        this.gradoAcademico = gradoAcademico;
    }

    public String getAreasFormacion() {
        return areasFormacion;
    }

    public void setAreasFormacion(String areasFormacion) {
        this.areasFormacion = areasFormacion;
    }

    public String getLineaInvestigacion() {
        return lineaInvestigacion;
    }

    public void setLineaInvestigacion(String lineaInvestigacion) {
        this.lineaInvestigacion = lineaInvestigacion;
    }

    public String getPerfilAcademico() {
        return perfilAcademico;
    }

    public void setPerfilAcademico(String perfilAcademico) {
        this.perfilAcademico = perfilAcademico;
    }

    public LocalDateTime getFechaAutorizacion() {
        return fechaAutorizacion;
    }

    public void setFechaAutorizacion(LocalDateTime fechaAutorizacion) {
        this.fechaAutorizacion = fechaAutorizacion;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }
}
