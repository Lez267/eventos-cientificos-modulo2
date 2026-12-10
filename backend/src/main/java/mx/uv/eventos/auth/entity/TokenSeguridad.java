package mx.uv.eventos.auth.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "tokens_seguridad")
public class TokenSeguridad {

    public static final String TIPO_CONFIRMACION_EVALUADOR = "CONFIRMACION_EVALUADOR";
    public static final String TIPO_RECUPERACION_CONTRASENA = "RECUPERACION_CONTRASENA";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_token")
    private Integer idToken;

    @Column(name = "token_hash", nullable = false, unique = true, length = 64)
    private String tokenHash;

    @Column(name = "tipo", nullable = false, length = 40)
    private String tipo;

    @Column(name = "id_usuario", nullable = false)
    private Integer idUsuario;

    @Column(name = "id_referencia")
    private Integer idReferencia;

    @Column(name = "creado_en", nullable = false)
    private LocalDateTime creadoEn;

    @Column(name = "expira_en", nullable = false)
    private LocalDateTime expiraEn;

    @Column(name = "usado_en")
    private LocalDateTime usadoEn;

    public TokenSeguridad() {
    }

    public TokenSeguridad(String tokenHash, String tipo, Integer idUsuario, Integer idReferencia, LocalDateTime expiraEn) {
        this.tokenHash = tokenHash;
        this.tipo = tipo;
        this.idUsuario = idUsuario;
        this.idReferencia = idReferencia;
        this.creadoEn = LocalDateTime.now();
        this.expiraEn = expiraEn;
    }

    public Integer getIdToken() {
        return idToken;
    }

    public String getTokenHash() {
        return tokenHash;
    }

    public String getTipo() {
        return tipo;
    }

    public Integer getIdUsuario() {
        return idUsuario;
    }

    public Integer getIdReferencia() {
        return idReferencia;
    }

    public LocalDateTime getCreadoEn() {
        return creadoEn;
    }

    public LocalDateTime getExpiraEn() {
        return expiraEn;
    }

    public LocalDateTime getUsadoEn() {
        return usadoEn;
    }

    public void setUsadoEn(LocalDateTime usadoEn) {
        this.usadoEn = usadoEn;
    }

    public boolean estaDisponible() {
        return usadoEn == null && expiraEn.isAfter(LocalDateTime.now());
    }
}
