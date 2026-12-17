package com.vaultpay.security;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;
import java.util.Map;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import com.vaultpay.entity.User;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

/**
 * Service for generating and validating HS256 JWT tokens.
 */
@Service
public class JwtService {

    private static final String HMAC_ALGORITHM = "HmacSHA256";
    private static final Base64.Encoder BASE64_URL_ENCODER = Base64.getUrlEncoder().withoutPadding();
    private static final Base64.Decoder BASE64_URL_DECODER = Base64.getUrlDecoder();

    private final byte[] secretBytes;
    private final long expirationMs;
    private final ObjectMapper objectMapper;

    public JwtService(
            @Value("${jwt.secret:VaultPaySecretKeyForJwtSigningMustBeAtLeast32BytesLong!}") String secret,
            @Value("${jwt.expiration-ms:86400000}") long expirationMs,
            ObjectMapper objectMapper) {
        this.secretBytes = secret.getBytes(StandardCharsets.UTF_8);
        this.expirationMs = expirationMs;
        this.objectMapper = objectMapper;
    }

    public String generateToken(User user) {
        long nowSeconds = Instant.now().getEpochSecond();
        long expSeconds = Instant.ofEpochMilli(System.currentTimeMillis() + expirationMs).getEpochSecond();

        Map<String, Object> header = Map.of("alg", "HS256", "typ", "JWT");
        Map<String, Object> payload = Map.of(
                "sub", user.getEmail(),
                "userId", user.getId(),
                "role", user.getRole().name(),
                "iat", nowSeconds,
                "exp", expSeconds
        );

        String encodedHeader = encodeJson(header);
        String encodedPayload = encodeJson(payload);
        String signingInput = encodedHeader + "." + encodedPayload;
        String signature = sign(signingInput);

        return signingInput + "." + signature;
    }

    public String extractUsername(String token) {
        Object sub = parseClaims(token).get("sub");
        return sub != null ? sub.toString() : null;
    }

    public Long extractUserId(String token) {
        Object userId = parseClaims(token).get("userId");
        return userId instanceof Number number ? number.longValue() : null;
    }

    public boolean isTokenValid(String token, UserDetails userDetails) {
        try {
            Map<String, Object> claims = parseClaims(token);
            String username = claims.get("sub") != null ? claims.get("sub").toString() : null;
            Date expiration = extractExpiration(claims);
            return username != null
                    && username.equals(userDetails.getUsername())
                    && expiration != null
                    && expiration.after(new Date());
        } catch (RuntimeException ex) {
            return false;
        }
    }

    private Date extractExpiration(Map<String, Object> claims) {
        Object exp = claims.get("exp");
        if (exp instanceof Number number) {
            return new Date(number.longValue() * 1000L);
        }
        return null;
    }

    private Map<String, Object> parseClaims(String token) {
        if (token == null || token.isBlank()) {
            throw new IllegalArgumentException("JWT token is missing");
        }

        String[] parts = token.split("\\.");
        if (parts.length != 3) {
            throw new IllegalArgumentException("Invalid JWT format");
        }

        String signingInput = parts[0] + "." + parts[1];
        String expectedSignature = sign(signingInput);

        byte[] actualSigBytes = parts[2].getBytes(StandardCharsets.UTF_8);
        byte[] expectedSigBytes = expectedSignature.getBytes(StandardCharsets.UTF_8);
        if (!MessageDigest.isEqual(actualSigBytes, expectedSigBytes)) {
            throw new IllegalArgumentException("Invalid JWT signature");
        }

        byte[] payloadBytes = BASE64_URL_DECODER.decode(parts[1]);
        return objectMapper.readValue(payloadBytes, new TypeReference<Map<String, Object>>() {});
    }

    private String encodeJson(Map<String, Object> data) {
        byte[] jsonBytes = objectMapper.writeValueAsBytes(data);
        return BASE64_URL_ENCODER.encodeToString(jsonBytes);
    }

    private String sign(String data) {
        try {
            Mac mac = Mac.getInstance(HMAC_ALGORITHM);
            mac.init(new SecretKeySpec(secretBytes, HMAC_ALGORITHM));
            byte[] signatureBytes = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            return BASE64_URL_ENCODER.encodeToString(signatureBytes);
        } catch (Exception ex) {
            throw new IllegalStateException("Failed to sign JWT token", ex);
        }
    }
}
