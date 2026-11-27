package br.com.cepapp.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import javax.crypto.Mac;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.Date;

@Service
public class JwtService {
    private final SecretKey key;
    private final long expiration;
    public record Identity(Long userId, String passwordVersion) {}

    public JwtService(@Value("${app.jwt.secret}") String secret, @Value("${app.jwt.expiration-ms}") long expiration) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expiration = expiration;
    }

    public String issue(Long id, String passwordHash) {
        long now = System.currentTimeMillis();
        return Jwts.builder().subject(id.toString()).claim("pwdv", passwordVersion(passwordHash))
            .issuedAt(new Date(now)).expiration(new Date(now + expiration)).signWith(key).compact();
    }

    public Identity parse(String token) {
        var claims = Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
        return new Identity(Long.valueOf(claims.getSubject()), claims.get("pwdv", String.class));
    }

    public boolean passwordMatches(Identity identity, String passwordHash) {
        if (identity.passwordVersion() == null) return false;
        return MessageDigest.isEqual(identity.passwordVersion().getBytes(StandardCharsets.UTF_8),
            passwordVersion(passwordHash).getBytes(StandardCharsets.UTF_8));
    }

    private String passwordVersion(String passwordHash) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(key.getEncoded(), "HmacSHA256"));
            byte[] fingerprint = mac.doFinal(("password-version:" + passwordHash).getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(fingerprint);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Não foi possível validar o token.", e);
        }
    }
}
