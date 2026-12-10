package mx.uv.eventos.common.mail;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Servicio compartido de notificaciones por correo electrónico y bandeja interna (RF-COM-06, RF-EVA-08).
 */
@Service
public class NotificacionService {

    private static final Logger log = LoggerFactory.getLogger(NotificacionService.class);

    private final NotificacionRepository notificacionRepository;
    private final JavaMailSender mailSender;
    private final boolean mailEnabled;
    private final String mailFrom;

    public NotificacionService(
            NotificacionRepository notificacionRepository,
            ObjectProvider<JavaMailSender> mailSenderProvider,
            @Value("${app.mail.enabled:false}") boolean mailEnabled,
            @Value("${app.mail.from:no-reply@eventos-cientificos.org}") String mailFrom
    ) {
        this.notificacionRepository = notificacionRepository;
        this.mailSender = mailSenderProvider.getIfAvailable();
        this.mailEnabled = mailEnabled;
        this.mailFrom = mailFrom;
    }

    @Transactional
    public Notificacion enviar(Integer idUsuario, String correoDestino, String asunto, String mensaje) {
        Notificacion guardada = notificacionRepository.save(new Notificacion(idUsuario, asunto, mensaje));

        if (mailEnabled && mailSender != null) {
            try {
                SimpleMailMessage email = new SimpleMailMessage();
                email.setFrom(mailFrom);
                email.setTo(correoDestino);
                email.setSubject(asunto);
                email.setText(mensaje);
                mailSender.send(email);
                log.info("Correo enviado a usuarioId={} asunto='{}'", idUsuario, asunto);
            } catch (Exception ex) {
                log.warn("No se pudo enviar correo SMTP a usuarioId={}: {}", idUsuario, ex.getMessage());
            }
        } else {
            log.info("[CORREO SIMULADO] Para={} | Asunto={} | Mensaje={}", correoDestino, asunto, mensaje);
        }

        return guardada;
    }
}
