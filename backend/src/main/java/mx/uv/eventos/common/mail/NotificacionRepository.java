package mx.uv.eventos.common.mail;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface NotificacionRepository extends JpaRepository<Notificacion, Integer> {
    List<Notificacion> findByIdUsuarioOrderByFechaEnvioDesc(Integer idUsuario);
    Optional<Notificacion> findByIdNotificacionAndIdUsuario(Integer idNotificacion, Integer idUsuario);
}
