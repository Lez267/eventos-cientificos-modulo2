package mx.uv.eventos.evaluadores.repository;

import mx.uv.eventos.evaluadores.entity.SolicitudDisponibilidad;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SolicitudDisponibilidadRepository extends JpaRepository<SolicitudDisponibilidad, Integer> {
    List<SolicitudDisponibilidad> findByIdSolicitudOrderByFechaInicioAsc(Integer idSolicitud);
}
