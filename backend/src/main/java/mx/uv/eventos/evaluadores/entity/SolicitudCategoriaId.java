package mx.uv.eventos.evaluadores.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class SolicitudCategoriaId implements Serializable {

    @Column(name = "id_solicitud")
    private Integer idSolicitud;

    @Column(name = "id_categoria")
    private Integer idCategoria;

    public SolicitudCategoriaId() {
    }

    public SolicitudCategoriaId(Integer idSolicitud, Integer idCategoria) {
        this.idSolicitud = idSolicitud;
        this.idCategoria = idCategoria;
    }

    public Integer getIdSolicitud() {
        return idSolicitud;
    }

    public Integer getIdCategoria() {
        return idCategoria;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof SolicitudCategoriaId that)) return false;
        return Objects.equals(idSolicitud, that.idSolicitud) && Objects.equals(idCategoria, that.idCategoria);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idSolicitud, idCategoria);
    }
}
