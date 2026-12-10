package mx.uv.eventos.auth.repository;

import mx.uv.eventos.auth.entity.UsuarioRol;
import mx.uv.eventos.auth.entity.UsuarioRolId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UsuarioRolRepository extends JpaRepository<UsuarioRol, UsuarioRolId> {
    List<UsuarioRol> findByIdIdUsuario(Integer idUsuario);
    boolean existsByIdIdUsuarioAndRolNombre(Integer idUsuario, String nombreRol);
}
