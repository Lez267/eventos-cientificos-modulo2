package mx.uv.eventos.common.audit;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "auditoria")
public class Auditoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_auditoria")
    private Integer idAuditoria;

    @Column(name = "id_usuario")
    private Integer idUsuario;

    @Column(name = "accion", nullable = false, length = 100)
    private String accion;

    @Column(name = "tabla_afectada", nullable = false, length = 50)
    private String tablaAfectada;

    @Column(name = "id_registro")
    private Integer idRegistro;

    @Column(name = "fecha", nullable = false)
    private LocalDateTime fecha;

    @Column(name = "detalles", columnDefinition = "TEXT")
    private String detalles;

    public Auditoria() {
    }

    public Auditoria(Integer idUsuario, String accion, String tablaAfectada, Integer idRegistro, String detalles) {
        this.idUsuario = idUsuario;
        this.accion = accion;
        this.tablaAfectada = tablaAfectada;
        this.idRegistro = idRegistro;
        this.fecha = LocalDateTime.now();
        this.detalles = detalles;
    }

    public Integer getIdAuditoria() {
        return idAuditoria;
    }

    public Integer getIdUsuario() {
        return idUsuario;
    }

    public String getAccion() {
        return accion;
    }

    public String getTablaAfectada() {
        return tablaAfectada;
    }

    public Integer getIdRegistro() {
        return idRegistro;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public String getDetalles() {
        return detalles;
    }
}
