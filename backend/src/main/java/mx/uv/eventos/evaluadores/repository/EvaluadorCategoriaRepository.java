package mx.uv.eventos.evaluadores.repository;

import mx.uv.eventos.evaluadores.entity.EvaluadorCategoria;
import mx.uv.eventos.evaluadores.entity.EvaluadorCategoriaId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EvaluadorCategoriaRepository extends JpaRepository<EvaluadorCategoria, EvaluadorCategoriaId> {
    List<EvaluadorCategoria> findByIdIdEvaluador(Integer idEvaluador);
    void deleteByIdIdEvaluador(Integer idEvaluador);
    long countByIdIdCategoria(Integer idCategoria);
}
