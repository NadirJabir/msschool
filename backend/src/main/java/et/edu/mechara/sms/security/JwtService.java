package et.edu.mechara.sms.security;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;

@Service
public class JwtService {
    private static final String ALGORITHM = "HmacSHA256";
    private final byte[] key;
    private final long accessTokenSeconds;
    private final long refreshTokenSeconds;
    private final ObjectMapper objectMapper;

    public JwtService(@Value("${app.jwt.secret:}") String secret,
                      @Value("${app.jwt.access-token-minutes:15}") long accessTokenMinutes,
                      @Value("${app.jwt.refresh-token-days:30}") long refreshTokenDays,
                      ObjectMapper objectMapper) {
        this.key = secret.getBytes(StandardCharsets.UTF_8);
        if (key.length < 32) {
            throw new IllegalStateException("app.jwt.secret must contain at least 256 bits (32 UTF-8 bytes)");
        }
        this.accessTokenSeconds = Math.multiplyExact(accessTokenMinutes, 60);
        this.refreshTokenSeconds = Math.multiplyExact(refreshTokenDays, 86400);
        this.objectMapper = objectMapper;
    }

    public String createAccessToken(String username) {
        return createToken(username, "access", accessTokenSeconds);
    }

    public String createRefreshToken(String username) {
        return createToken(username, "refresh", refreshTokenSeconds);
    }

    public String validateAccessToken(String token) {
        return validate(token, "access");
    }

    public String validateRefreshToken(String token) {
        return validate(token, "refresh");
    }

    public long accessTokenSeconds() {
        return accessTokenSeconds;
    }

    private String createToken(String username, String type, long lifetimeSeconds) {
        try {
            String header = encode(objectMapper.writeValueAsBytes(Map.of("alg", "HS256", "typ", "JWT")));
            long now = Instant.now().getEpochSecond();
            String payload = encode(objectMapper.writeValueAsBytes(Map.of(
                    "sub", username, "typ", type, "iat", now, "exp", now + lifetimeSeconds)));
            String unsigned = header + "." + payload;
            return unsigned + "." + encode(sign(unsigned));
        } catch (Exception exception) {
            throw new IllegalStateException("Unable to create authentication token", exception);
        }
    }

    private String validate(String token, String expectedType) {
        try {
            String[] parts = token.split("\\.", -1);
            if (parts.length != 3) throw new IllegalArgumentException("Invalid token");
            Map<String, Object> header = objectMapper.readValue(decode(parts[0]), new TypeReference<>() {});
            if (!"HS256".equals(header.get("alg"))) throw new IllegalArgumentException("Invalid token algorithm");
            byte[] expected = sign(parts[0] + "." + parts[1]);
            byte[] actual = Base64.getUrlDecoder().decode(parts[2]);
            if (!java.security.MessageDigest.isEqual(expected, actual)) throw new IllegalArgumentException("Invalid token signature");
            Map<String, Object> claims = objectMapper.readValue(decode(parts[1]), new TypeReference<>() {});
            if (!expectedType.equals(claims.get("typ"))) throw new IllegalArgumentException("Invalid token type");
            Object expiry = claims.get("exp");
            if (!(expiry instanceof Number number) || number.longValue() <= Instant.now().getEpochSecond())
                throw new IllegalArgumentException("Expired token");
            Object subject = claims.get("sub");
            if (!(subject instanceof String username) || username.isBlank())
                throw new IllegalArgumentException("Invalid token subject");
            return username;
        } catch (IllegalArgumentException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new IllegalArgumentException("Invalid token", exception);
        }
    }

    private byte[] sign(String value) throws Exception {
        Mac mac = Mac.getInstance(ALGORITHM);
        mac.init(new SecretKeySpec(key, ALGORITHM));
        return mac.doFinal(value.getBytes(StandardCharsets.US_ASCII));
    }

    private static String encode(byte[] bytes) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private static byte[] decode(String value) {
        return Base64.getUrlDecoder().decode(value);
    }
}
