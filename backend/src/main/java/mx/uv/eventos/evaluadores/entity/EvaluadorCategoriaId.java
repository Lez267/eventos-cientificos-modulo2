package mx.uv.eventos.evaluadores.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class EvaluadorCategoriaId implements Serializable {

    @Column(name = "id_evaluador")
    private Integer idEvaluador;

    @Column(name = "id_categoria")
    private Integer idCategoria;

    public EvaluadorCategoriaId() {
    }

    public EvaluadorCategoriaId(Integer idEvaluador, Integer idCategoria) {
        this.idEvaluador = idEvaluador;
        this.idCategoria = idCategoria;
    }

    public Integer getIdEvaluador() {
        return idEvaluador;
    }

    public Integer getIdCategoria() {
        return idCategoria;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof EvaluadorCategoriaId that)) return false;
        return Objects.equals(idEvaluador, that.idEvaluador) && Objects.equals(idCategoria, that.idCategoria);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idEvaluador, idCategoria);
    }
}
