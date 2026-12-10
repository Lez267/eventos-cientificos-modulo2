package mx.uv.eventos.common.audit;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AuditoriaRepository extends JpaRepository<Auditoria, Integer> {
    Page<Auditoria> findAllByOrderByFechaDesc(Pageable pageable);
    List<Auditoria> findTop10ByOrderByFechaDesc();
}
