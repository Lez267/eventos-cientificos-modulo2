package mx.uv.eventos.common.security;

import mx.uv.eventos.common.api.ApiException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;
import java.util.regex.Pattern;

/**
 * Política de contraseñas seguras (RNF-SEG-01) y generación/hash de tokens de un solo uso.
 */
public final class PasswordPolicy {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private static final Pattern MAYUSCULA = Pattern.compile("[A-Z]");
    private static final Pattern MINUSCULA = Pattern.compile("[a-z]");
    private static final Pattern DIGITO = Pattern.compile("[0-9]");
    private static final Pattern ESPECIAL = Pattern.compile("[^A-Za-z0-9]");

    private PasswordPolicy() {
    }

    public static void validar(String contrasena) {
        if (contrasena == null || contrasena.length() < 10 || contrasena.length() > 128) {
            throw ApiException.badRequest("CONTRASENA_DEBIL",
                    "La contraseña debe tener entre 10 y 128 caracteres, incluyendo mayúscula, minúscula, número y símbolo.");
        }
        if (!MAYUSCULA.matcher(contrasena).find()
                || !MINUSCULA.matcher(contrasena).find()
                || !DIGITO.matcher(contrasena).find()
                || !ESPECIAL.matcher(contrasena).find()) {
            throw ApiException.badRequest("CONTRASENA_DEBIL",
                    "La contraseña debe incluir al menos una letra mayúscula, una minúscula, un número y un carácter especial.");
        }
    }

    public static String generarTokenSeguro() {
        byte[] bytes = new byte[32];
        SECURE_RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    public static String sha256Hex(String valor) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(valor.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (Exception e) {
            throw new IllegalStateException("No fue posible generar hash SHA-256.", e);
        }
    }
}
