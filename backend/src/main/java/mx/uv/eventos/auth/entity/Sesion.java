package mx.uv.eventos.auth.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "sesiones")
public class Sesion {

    @Id
    @Column(name = "id_sesion", length = 64)
    private String idSesion;

    @Column(name = "id_usuario", nullable = false)
    private Integer idUsuario;

    @Column(name = "creada_en", nullable = false)
    private LocalDateTime creadaEn;

    @Column(name = "ultimo_acceso", nullable = false)
    private LocalDateTime ultimoAcceso;

    @Column(name = "expira_en", nullable = false)
    private LocalDateTime expiraEn;

    @Column(name = "revocada", nullable = false)
    private boolean revocada = false;

    @Column(name = "ip_origen", length = 64)
    private String ipOrigen;

    public Sesion() {
    }

    public Sesion(String idSesion, Integer idUsuario, LocalDateTime expiraEn, String ipOrigen) {
        LocalDateTime ahora = LocalDateTime.now();
        this.idSesion = idSesion;
        this.idUsuario = idUsuario;
        this.creadaEn = ahora;
        this.ultimoAcceso = ahora;
        this.expiraEn = expiraEn;
        this.revocada = false;
        this.ipOrigen = ipOrigen;
    }

    public String getIdSesion() {
        return idSesion;
    }

    public Integer getIdUsuario() {
        return idUsuario;
    }

    public LocalDateTime getCreadaEn() {
        return creadaEn;
    }

    public LocalDateTime getUltimoAcceso() {
        return ultimoAcceso;
    }

    public void setUltimoAcceso(LocalDateTime ultimoAcceso) {
        this.ultimoAcceso = ultimoAcceso;
    }

    public LocalDateTime getExpiraEn() {
        return expiraEn;
    }

    public boolean isRevocada() {
        return revocada;
    }

    public void setRevocada(boolean revocada) {
        this.revocada = revocada;
    }

    public String getIpOrigen() {
        return ipOrigen;
    }
}
