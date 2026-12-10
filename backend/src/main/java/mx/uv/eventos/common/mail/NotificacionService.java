package mx.uv.eventos.common.mail;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Map;

/**
 * Servicio compartido de notificaciones por correo electrónico y bandeja interna (RF-COM-06, RF-EVA-08).
 * Soporta envío real por API HTTPS (Resend, ideal para Render Free) o por SMTP estándar (JavaMailSender).
 */
@Service
public class NotificacionService {

    private static final Logger log = LoggerFactory.getLogger(NotificacionService.class);

    private final NotificacionRepository notificacionRepository;
    private final JavaMailSender mailSender;
    private final ObjectMapper objectMapper;
    private final HttpClient httpClient;
    private final boolean mailEnabled;
    private final String mailFrom;
    private final String resendApiKey;

    public NotificacionService(
            NotificacionRepository notificacionRepository,
            ObjectProvider<JavaMailSender> mailSenderProvider,
            ObjectMapper objectMapper,
            @Value("${app.mail.enabled:false}") boolean mailEnabled,
            @Value("${app.mail.from:no-reply@eventos-cientificos.org}") String mailFrom,
            @Value("${app.mail.resend-api-key:}") String resendApiKey
    ) {
        this.notificacionRepository = notificacionRepository;
        this.mailSender = mailSenderProvider.getIfAvailable();
        this.objectMapper = objectMapper;
        this.httpClient = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
        this.mailEnabled = mailEnabled;
        this.mailFrom = mailFrom;
        this.resendApiKey = resendApiKey != null ? resendApiKey.trim() : "";
    }

    @Transactional
    public Notificacion enviar(Integer idUsuario, String correoDestino, String asunto, String mensaje) {
        Notificacion guardada = notificacionRepository.save(new Notificacion(idUsuario, asunto, mensaje));

        if (!resendApiKey.isEmpty()) {
            enviarPorResendHttps(idUsuario, correoDestino, asunto, mensaje);
        } else if (mailEnabled && mailSender != null) {
            enviarPorSmtp(idUsuario, correoDestino, asunto, mensaje);
        } else {
            log.info("[CORREO SIMULADO] Para={} | Asunto={} | Mensaje={}", correoDestino, asunto, mensaje);
        }

        return guardada;
    }

    private void enviarPorResendHttps(Integer idUsuario, String correoDestino, String asunto, String mensaje) {
        try {
            String payload = objectMapper.writeValueAsString(Map.of(
                    "from", mailFrom,
                    "to", List.of(correoDestino),
                    "subject", asunto,
                    "text", mensaje
            ));

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://api.resend.com/emails"))
                    .timeout(Duration.ofSeconds(15))
                    .header("Authorization", "Bearer " + resendApiKey)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(payload))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                log.info("Correo enviado vía Resend HTTPS a usuarioId={} asunto='{}'", idUsuario, asunto);
            } else {
                log.warn("Resend devolvió HTTP {} para usuarioId={}: {}", response.statusCode(), idUsuario, response.body());
            }
        } catch (Exception ex) {
            log.warn("No se pudo enviar correo vía Resend HTTPS a usuarioId={}: {}", idUsuario, ex.getMessage());
        }
    }

    private void enviarPorSmtp(Integer idUsuario, String correoDestino, String asunto, String mensaje) {
        try {
            SimpleMailMessage email = new SimpleMailMessage();
            email.setFrom(mailFrom);
            email.setTo(correoDestino);
            email.setSubject(asunto);
            email.setText(mensaje);
            mailSender.send(email);
            log.info("Correo enviado vía SMTP a usuarioId={} asunto='{}'", idUsuario, asunto);
        } catch (Exception ex) {
            log.warn("No se pudo enviar correo SMTP a usuarioId={}: {}", idUsuario, ex.getMessage());
        }
    }
}
