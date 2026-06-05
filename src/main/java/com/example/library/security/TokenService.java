package com.example.library.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;

@Component
public class TokenService {
    private final String secret;
    private final long ttlSeconds;

    public TokenService(
            @Value("${library.token-secret}") String secret,
            @Value("${library.token-ttl-seconds}") long ttlSeconds) {
        this.secret = secret;
        this.ttlSeconds = ttlSeconds;
    }

    public String issue(Long userId, String role) {
        long exp = Instant.now().getEpochSecond() + ttlSeconds;
        String body = userId + ":" + role + ":" + exp;
        return body + "." + sign(body);
    }

    public TokenPayload verify(String token) {
        String[] parts = token == null ? new String[0] : token.split("\\.", 2);
        if (parts.length != 2 || !sign(parts[0]).equals(parts[1])) {
            throw new SecurityException("Token无效");
        }
        String[] body = parts[0].split(":", 3);
        if (body.length != 3 || Long.parseLong(body[2]) < Instant.now().getEpochSecond()) {
            throw new SecurityException("Token已过期");
        }
        return new TokenPayload(Long.parseLong(body[0]), body[1]);
    }

    private String sign(String body) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return Base64.getUrlEncoder().withoutPadding()
                    .encodeToString(mac.doFinal(body.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception ex) {
            throw new IllegalStateException("Token签名失败", ex);
        }
    }
}
