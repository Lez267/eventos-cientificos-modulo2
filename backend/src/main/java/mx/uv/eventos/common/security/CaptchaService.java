package mx.uv.eventos.common.security;

import mx.uv.eventos.common.api.ApiException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Mecanismo antiautomatización (CAPTCHA matemático firmado con HMAC y de un solo uso)
 * para formularios públicos (RNF-SEG-08).
 */
@Service
public class CaptchaService {

    private final byte[] secretBytes;
    private final SecureRandom random = new SecureRandom();
    private final Set<String> usados = ConcurrentHashMap.newKeySet();

    public CaptchaService(@Value("${app.security.captcha-secret}") String secret) {
        this.secretBytes = secret.getBytes(StandardCharsets.UTF_8);
    }

    public record CaptchaChallenge(String token, String pregunta, long expiraEnSegundos) {
    }

    public CaptchaChallenge generar() {
        int a = 2 + random.nextInt(15);
        int b = 1 + random.nextInt(12);
        int respuesta = a + b;
        String nonce = PasswordPolicy.generarTokenSeguro().substring(0, 12);
        long expira = Instant.now().plusSeconds(300).getEpochSecond();
        String payload = nonce + ":" + respuesta + ":" + expira;
        String firma = firmar(payload);
        String token = Base64.getUrlEncoder().withoutPadding()
                .encodeToString((payload + ":" + firma).getBytes(StandardCharsets.UTF_8));
        return new CaptchaChallenge(token, "¿Cuánto es " + a + " + " + b + "?", 300);
    }

    public void validar(String token, String respuestaUsuario) {
        if (token == null || token.isBlank() || respuestaUsuario == null || respuestaUsuario.isBlank()) {
            throw ApiException.badRequest("CAPTCHA_INVALIDO",
                    "Completa la verificación de seguridad para continuar.");
        }
        try {
            String decoded = new String(Base64.getUrlDecoder().decode(token), StandardCharsets.UTF_8);
            String[] partes = decoded.split(":");
            if (partes.length != 4) {
                throw ApiException.badRequest("CAPTCHA_INVALIDO", "La verificación de seguridad no es válida. Genera una nueva.");
            }
            String nonce = partes[0];
            String esperada = partes[1];
            long expira = Long.parseLong(partes[2]);
            String firmaRecibida = partes[3];

            if (Instant.now().getEpochSecond() > expira) {
                throw ApiException.badRequest("CAPTCHA_EXPIRADO", "La verificación de seguridad expiró. Solicita una nueva.");
            }
            String firmaEsperada = firmar(nonce + ":" + esperada + ":" + expira);
            if (!MessageDigest.isEqual(firmaEsperada.getBytes(StandardCharsets.UTF_8), firmaRecibida.getBytes(StandardCharsets.UTF_8))) {
                throw ApiException.badRequest("CAPTCHA_INVALIDO", "La verificación de seguridad no es válida.");
            }
            if (!esperada.equals(respuestaUsuario.trim())) {
                throw ApiException.badRequest("CAPTCHA_INCORRECTO", "La respuesta de verificación es incorrecta. Inténtalo nuevamente.");
            }
            if (!usados.add(nonce)) {
                throw ApiException.badRequest("CAPTCHA_USADO", "Esta verificación ya fue utilizada. Solicita una nueva.");
            }
            if (usados.size() > 10_000) {
                usados.clear();
            }
        } catch (ApiException ex) {
            throw ex;
        } catch (Exception ex) {
            throw ApiException.badRequest("CAPTCHA_INVALIDO", "La verificación de seguridad no es válida. Inténtalo nuevamente.");
        }
    }

    private String firmar(String data) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secretBytes, "HmacSHA256"));
            byte[] raw = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(raw);
        } catch (Exception e) {
            throw new IllegalStateException("Error al firmar verificación CAPTCHA.", e);
        }
    }
}
