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
import java.util.concurrent.CompletableFuture;

/**
 * Servicio compartido de notificaciones por correo electrónico y bandeja interna (RF-COM-06, RF-EVA-08).
 * Guarda primero en `notificaciones` y despacha el envío de red de forma asíncrona para responder en < 1s (RNF-REN-01).
 *
 * Prioridad de envío real por HTTPS (nunca bloqueado en Render Free):
 * 1. MAIL_WEBHOOK_URL (ej. Google Apps Script con Gmail propio, envía a cualquier destinatario).
 * 2. BREVO_API_KEY (API HTTPS de Brevo).
 * 3. RESEND_API_KEY (API HTTPS de Resend).
 * 4. SMTP estándar (JavaMailSender) si MAIL_ENABLED=true.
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
    private final String mailFromName;
    private final String webhookUrl;
    private final String brevoApiKey;
    private final String resendApiKey;

    public NotificacionService(
            NotificacionRepository notificacionRepository,
            ObjectProvider<JavaMailSender> mailSenderProvider,
            ObjectMapper objectMapper,
            @Value("${app.mail.enabled:false}") boolean mailEnabled,
            @Value("${app.mail.from:no-reply@eventos-cientificos.org}") String mailFrom,
            @Value("${app.mail.from-name:Plataforma de Eventos Científicos}") String mailFromName,
            @Value("${app.mail.webhook-url:}") String webhookUrl,
            @Value("${app.mail.brevo-api-key:}") String brevoApiKey,
            @Value("${app.mail.resend-api-key:}") String resendApiKey
    ) {
        this.notificacionRepository = notificacionRepository;
        this.mailSender = mailSenderProvider.getIfAvailable();
        this.objectMapper = objectMapper;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(8))
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();
        this.mailEnabled = mailEnabled;
        this.mailFrom = mailFrom;
        this.mailFromName = mailFromName;
        this.webhookUrl = webhookUrl != null ? webhookUrl.trim() : "";
        this.brevoApiKey = brevoApiKey != null ? brevoApiKey.trim() : "";
        this.resendApiKey = resendApiKey != null ? resendApiKey.trim() : "";
    }

    @Transactional
    public Notificacion enviar(Integer idUsuario, String correoDestino, String asunto, String mensaje) {
        Notificacion guardada = notificacionRepository.save(new Notificacion(idUsuario, asunto, mensaje));

        if (!webhookUrl.isEmpty()) {
            CompletableFuture.runAsync(() -> enviarPorWebhookHttps(idUsuario, correoDestino, asunto, mensaje));
        } else if (!brevoApiKey.isEmpty()) {
            CompletableFuture.runAsync(() -> enviarPorBrevoHttps(idUsuario, correoDestino, asunto, mensaje));
        } else if (!resendApiKey.isEmpty()) {
            CompletableFuture.runAsync(() -> enviarPorResendHttps(idUsuario, correoDestino, asunto, mensaje));
        } else if (mailEnabled && mailSender != null) {
            CompletableFuture.runAsync(() -> enviarPorSmtp(idUsuario, correoDestino, asunto, mensaje));
        } else {
            log.info("[CORREO SIMULADO] Para={} | Asunto={} | Mensaje={}", correoDestino, asunto, mensaje);
        }

        return guardada;
    }

    private void enviarPorWebhookHttps(Integer idUsuario, String correoDestino, String asunto, String mensaje) {
        try {
            String payload = objectMapper.writeValueAsString(Map.of(
                    "to", correoDestino,
                    "subject", asunto,
                    "text", mensaje,
                    "fromName", mailFromName
            ));

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(webhookUrl))
                    .timeout(Duration.ofSeconds(15))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(payload))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                log.info("Correo enviado vía Webhook HTTPS a usuarioId={} destino={} asunto='{}'", idUsuario, correoDestino, asunto);
            } else {
                log.warn("Webhook de correo devolvió HTTP {} para usuarioId={}: {}", response.statusCode(), idUsuario, response.body());
            }
        } catch (Exception ex) {
            log.warn("No se pudo enviar correo vía Webhook HTTPS a usuarioId={}: {}", idUsuario, ex.getMessage());
        }
    }

    private void enviarPorBrevoHttps(Integer idUsuario, String correoDestino, String asunto, String mensaje) {
        try {
            String payload = objectMapper.writeValueAsString(Map.of(
                    "sender", Map.of("name", mailFromName, "email", mailFrom),
                    "to", List.of(Map.of("email", correoDestino)),
                    "subject", asunto,
                    "textContent", mensaje
            ));

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://api.brevo.com/v3/smtp/email"))
                    .timeout(Duration.ofSeconds(15))
                    .header("api-key", brevoApiKey)
                    .header("Content-Type", "application/json")
                    .header("Accept", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(payload))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                log.info("Correo enviado vía Brevo HTTPS a usuarioId={} destino={} asunto='{}'", idUsuario, correoDestino, asunto);
            } else {
                log.warn("Brevo devolvió HTTP {} para usuarioId={}: {}", response.statusCode(), idUsuario, response.body());
            }
        } catch (Exception ex) {
            log.warn("No se pudo enviar correo vía Brevo HTTPS a usuarioId={}: {}", idUsuario, ex.getMessage());
        }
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
