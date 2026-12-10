package mx.uv.eventos.evaluadores.repository;

import mx.uv.eventos.evaluadores.entity.SolicitudEvaluador;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SolicitudEvaluadorRepository extends JpaRepository<SolicitudEvaluador, Integer> {

    Optional<SolicitudEvaluador> findByFolioIgnoreCase(String folio);

    boolean existsByUsuarioCorreoIgnoreCaseAndEstadoIn(String correo, List<String> estados);

    long countByEstado(String estado);

    @Query("""
            SELECT s FROM SolicitudEvaluador s
            JOIN s.usuario u
            WHERE (:estado IS NULL OR :estado = '' OR s.estado = :estado)
              AND (
                :busqueda IS NULL OR :busqueda = '' OR
                LOWER(u.nombre) LIKE LOWER(CONCAT('%', :busqueda, '%')) OR
                LOWER(u.apellidos) LIKE LOWER(CONCAT('%', :busqueda, '%')) OR
                LOWER(u.correo) LIKE LOWER(CONCAT('%', :busqueda, '%')) OR
                LOWER(s.institucion) LIKE LOWER(CONCAT('%', :busqueda, '%')) OR
                LOWER(s.folio) LIKE LOWER(CONCAT('%', :busqueda, '%'))
              )
            ORDER BY s.fechaSolicitud DESC
            """)
    Page<SolicitudEvaluador> buscarConFiltros(
            @Param("estado") String estado,
            @Param("busqueda") String busqueda,
            Pageable pageable
    );
}
