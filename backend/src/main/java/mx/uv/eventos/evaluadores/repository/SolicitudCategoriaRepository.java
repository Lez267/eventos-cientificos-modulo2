package mx.uv.eventos.evaluadores.repository;

import mx.uv.eventos.evaluadores.entity.SolicitudCategoria;
import mx.uv.eventos.evaluadores.entity.SolicitudCategoriaId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SolicitudCategoriaRepository extends JpaRepository<SolicitudCategoria, SolicitudCategoriaId> {
    List<SolicitudCategoria> findByIdIdSolicitud(Integer idSolicitud);
}
