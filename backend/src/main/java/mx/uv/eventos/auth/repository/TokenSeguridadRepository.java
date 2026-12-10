package mx.uv.eventos.auth.repository;

import mx.uv.eventos.auth.entity.TokenSeguridad;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TokenSeguridadRepository extends JpaRepository<TokenSeguridad, Integer> {
    Optional<TokenSeguridad> findByTokenHashAndTipo(String tokenHash, String tipo);
    List<TokenSeguridad> findByIdUsuarioAndTipoAndUsadoEnIsNull(Integer idUsuario, String tipo);
}
