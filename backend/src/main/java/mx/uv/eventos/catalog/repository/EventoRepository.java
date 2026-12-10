package mx.uv.eventos.catalog.repository;

import mx.uv.eventos.catalog.entity.Evento;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EventoRepository extends JpaRepository<Evento, Integer> {
    Optional<Evento> findFirstByOrderByIdEventoDesc();
}
