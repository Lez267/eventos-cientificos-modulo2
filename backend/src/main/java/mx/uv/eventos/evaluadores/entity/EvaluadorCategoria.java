package mx.uv.eventos.evaluadores.entity;

import jakarta.persistence.*;
import mx.uv.eventos.catalog.entity.Categoria;

@Entity
@Table(name = "evaluador_categoria")
public class EvaluadorCategoria {

    @EmbeddedId
    private EvaluadorCategoriaId id;

    @ManyToOne(fetch = FetchType.EAGER)
    @MapsId("idCategoria")
    @JoinColumn(name = "id_categoria", nullable = false)
    private Categoria categoria;

    public EvaluadorCategoria() {
    }

    public EvaluadorCategoria(Integer idEvaluador, Categoria categoria) {
        this.id = new EvaluadorCategoriaId(idEvaluador, categoria.getIdCategoria());
        this.categoria = categoria;
    }

    public EvaluadorCategoriaId getId() {
        return id;
    }

    public Categoria getCategoria() {
        return categoria;
    }
}
