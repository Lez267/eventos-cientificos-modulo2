package mx.uv.eventos.evaluadores.entity;

import jakarta.persistence.*;
import mx.uv.eventos.auth.entity.Usuario;

import java.time.LocalDateTime;

@Entity
@Table(name = "solicitudes_evaluador")
public class SolicitudEvaluador {

    public static final String ESTADO_PENDIENTE = "PENDIENTE";
    public static final String ESTADO_APROBADA = "APROBADA";
    public static final String ESTADO_CONFIRMADA = "CONFIRMADA";
    public static final String ESTADO_RECHAZADA = "RECHAZADA";
    public static final String ESTADO_DECLINADA = "DECLINADA";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_solicitud")
    private Integer idSolicitud;

    @Column(name = "folio", nullable = false, unique = true, length = 32)
    private String folio;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_usuario", nullable = false)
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

    @Column(name = "estado", nullable = false, length = 20)
    private String estado = ESTADO_PENDIENTE;

    @Column(name = "fecha_solicitud", nullable = false)
    private LocalDateTime fechaSolicitud;

    @Column(name = "fecha_respuesta")
    private LocalDateTime fechaRespuesta;

    @Column(name = "observaciones", columnDefinition = "TEXT")
    private String observaciones;

    @Column(name = "id_revisor")
    private Integer idRevisor;

    @Column(name = "consentimiento_priv", nullable = false)
    private boolean consentimientoPrivacidad = true;

    public SolicitudEvaluador() {
    }

    public Integer getIdSolicitud() {
        return idSolicitud;
    }

    public String getFolio() {
        return folio;
    }

    public void setFolio(String folio) {
        this.folio = folio;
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

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public LocalDateTime getFechaSolicitud() {
        return fechaSolicitud;
    }

    public void setFechaSolicitud(LocalDateTime fechaSolicitud) {
        this.fechaSolicitud = fechaSolicitud;
    }

    public LocalDateTime getFechaRespuesta() {
        return fechaRespuesta;
    }

    public void setFechaRespuesta(LocalDateTime fechaRespuesta) {
        this.fechaRespuesta = fechaRespuesta;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

    public Integer getIdRevisor() {
        return idRevisor;
    }

    public void setIdRevisor(Integer idRevisor) {
        this.idRevisor = idRevisor;
    }

    public boolean isConsentimientoPrivacidad() {
        return consentimientoPrivacidad;
    }

    public void setConsentimientoPrivacidad(boolean consentimientoPrivacidad) {
        this.consentimientoPrivacidad = consentimientoPrivacidad;
    }
}
