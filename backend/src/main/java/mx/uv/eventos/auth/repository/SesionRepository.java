package mx.uv.eventos.auth.repository;

import mx.uv.eventos.auth.entity.Sesion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SesionRepository extends JpaRepository<Sesion, String> {
    List<Sesion> findByIdUsuarioAndRevocadaFalse(Integer idUsuario);
}
