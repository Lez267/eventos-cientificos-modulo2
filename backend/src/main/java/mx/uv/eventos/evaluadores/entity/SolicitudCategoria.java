package mx.uv.eventos.evaluadores.entity;

import jakarta.persistence.*;
import mx.uv.eventos.catalog.entity.Categoria;

@Entity
@Table(name = "solicitud_categoria")
public class SolicitudCategoria {

    @EmbeddedId
    private SolicitudCategoriaId id;

    @ManyToOne(fetch = FetchType.EAGER)
    @MapsId("idCategoria")
    @JoinColumn(name = "id_categoria", nullable = false)
    private Categoria categoria;

    public SolicitudCategoria() {
    }

    public SolicitudCategoria(Integer idSolicitud, Categoria categoria) {
        this.id = new SolicitudCategoriaId(idSolicitud, categoria.getIdCategoria());
        this.categoria = categoria;
    }

    public SolicitudCategoriaId getId() {
        return id;
    }

    public Categoria getCategoria() {
        return categoria;
    }
}
