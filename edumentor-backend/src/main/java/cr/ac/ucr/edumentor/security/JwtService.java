package cr.ac.ucr.edumentor.security;

import cr.ac.ucr.edumentor.entity.Usuario;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.Optional;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class JwtService {

    private final SecretKey secretKey;
    private final Duration expiration;

    // Paso 13: Inicializa la llave criptografica HMAC-SHA a partir de app.jwt.secret (en Base64)
    // y el tiempo de vida del token (por defecto 1 hora = PT1H en application.properties).
    public JwtService(
            @Value("${app.jwt.secret}") String secret,
            @Value("${app.jwt.expiration:PT1H}") Duration expiration) {
        this.secretKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
        this.expiration = expiration;
    }

    // Paso 14: Construye y firma el JWT con los datos minimos necesarios:
    // sub (email), uid (id), rol, fecha de emision (iat) y expiracion (exp).
    public String generateToken(Usuario user) {
        Instant now = Instant.now();
        return Jwts.builder()
                .subject(user.getEmail())
                .claim("uid", user.getId())
                .claim("rol", user.getRol().name())
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(expiration)))
                .signWith(secretKey)
                .compact();
    }

    // Paso 15: Valida la firma digital y expiracion de un JWT recibido.
    // Si es autentico y vigente devuelve el email (subject); si fue alterado o vencio, devuelve Optional.empty().
    public Optional<String> validateAndGetSubject(String token) {
        try {
            return Optional.ofNullable(Jwts.parser()
                    .verifyWith(secretKey)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload()
                    .getSubject());
        } catch (JwtException | IllegalArgumentException e) {
            return Optional.empty();
        }
    }
}
