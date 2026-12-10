package mx.uv.eventos.evaluadores.repository;

import mx.uv.eventos.evaluadores.entity.Disponibilidad;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DisponibilidadRepository extends JpaRepository<Disponibilidad, Integer> {
    List<Disponibilidad> findByIdEvaluadorOrderByFechaInicioAsc(Integer idEvaluador);
    void deleteByIdEvaluador(Integer idEvaluador);
}
