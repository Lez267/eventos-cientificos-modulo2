package mx.uv.eventos.common.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Date;
import java.util.Set;

@Service
public class JwtService {

    private final SecretKey key;
    private final long maxHours;

    public JwtService(
            @Value("${app.security.jwt-secret}") String secret,
            @Value("${app.security.session-max-hours:8}") long maxHours
    ) {
        this.key = deriveKey(secret);
        this.maxHours = maxHours;
    }

    private SecretKey deriveKey(String secret) {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256")
                    .digest(secret.getBytes(StandardCharsets.UTF_8));
            return Keys.hmacShaKeyFor(hash);
        } catch (Exception e) {
            throw new IllegalStateException("No fue posible inicializar la clave criptográfica JWT.", e);
        }
    }

    public String generarToken(Integer idUsuario, String correo, String idSesion, Set<String> roles) {
        Instant ahora = Instant.now();
        Instant expira = ahora.plusSeconds(maxHours * 3600);
        return Jwts.builder()
                .id(idSesion)
                .subject(String.valueOf(idUsuario))
                .claim("correo", correo)
                .claim("roles", roles)
                .issuedAt(Date.from(ahora))
                .expiration(Date.from(expira))
                .signWith(key)
                .compact();
    }

    public Claims parseToken(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
