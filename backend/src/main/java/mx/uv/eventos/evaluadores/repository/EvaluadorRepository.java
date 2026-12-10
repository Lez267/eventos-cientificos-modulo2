package mx.uv.eventos.evaluadores.repository;

import mx.uv.eventos.evaluadores.entity.Evaluador;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EvaluadorRepository extends JpaRepository<Evaluador, Integer> {
    Optional<Evaluador> findByUsuarioIdUsuario(Integer idUsuario);
    List<Evaluador> findByActivoTrueOrderByFechaAutorizacionDesc();
    List<Evaluador> findAllByOrderByFechaAutorizacionDesc();
    long countByActivoTrue();
}
