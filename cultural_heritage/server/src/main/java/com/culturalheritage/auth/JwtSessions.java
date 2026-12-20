package com.culturalheritage.auth;

import com.culturalheritage.exception.AuthException;
import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JOSEObjectType;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.text.ParseException;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/** 单实例 JWT 会话登记，支持立即注销与到期清理。 */
@Component
public class JwtSessions {
    private static final String ISSUER = "cultural-heritage";
    private static final int MAX_SESSIONS = 20_000;
    private final String encodedKey;
    private final long normalLifetime;
    private final long rememberedLifetime;
    private final ConcurrentMap<String, ActiveSession> active = new ConcurrentHashMap<>();

    public JwtSessions(@Value("${heritage.auth.jwt-secret}") String encodedKey,
                       @Value("${heritage.auth.jwt-seconds}") long normalLifetime,
                       @Value("${heritage.auth.remember-seconds}") long rememberedLifetime) {
        if (normalLifetime < 60 || rememberedLifetime < normalLifetime || rememberedLifetime > 604800) {
            throw new IllegalArgumentException("JWT有效期配置不合法");
        }
        this.encodedKey = encodedKey;
        this.normalLifetime = normalLifetime;
        this.rememberedLifetime = rememberedLifetime;
    }

    public synchronized IssuedToken issue(long userId, SessionArea area, boolean remember) {
        Instant now = Instant.now();
        active.entrySet().removeIf(item -> !item.getValue().expires().isAfter(now));
        if (active.size() >= MAX_SESSIONS) {
            throw new AuthException(HttpStatus.SERVICE_UNAVAILABLE, "当前登录人数较多，请稍后重试");
        }
        long seconds = remember ? rememberedLifetime : normalLifetime;
        Instant expires = now.plusSeconds(seconds);
        String sessionId = UUID.randomUUID().toString();
        JWTClaimsSet claims = new JWTClaimsSet.Builder()
                .issuer(ISSUER).subject(Long.toString(userId)).audience(area.audience())
                .jwtID(sessionId).issueTime(Date.from(now)).expirationTime(Date.from(expires)).build();
        SignedJWT jwt = new SignedJWT(new JWSHeader.Builder(JWSAlgorithm.HS256).type(JOSEObjectType.JWT).build(), claims);
        try {
            jwt.sign(new MACSigner(key()));
        } catch (JOSEException exception) {
            throw unavailable();
        }
        active.put(sessionId, new ActiveSession(userId, expires));
        return new IssuedToken(jwt.serialize(), (int) seconds);
    }

    public Session read(String header) {
        if (header == null || !header.startsWith("Bearer ") || header.length() > 4096) {
            throw invalid();
        }
        try {
            SignedJWT jwt = SignedJWT.parse(header.substring(7));
            if (!JWSAlgorithm.HS256.equals(jwt.getHeader().getAlgorithm())
                    || !JOSEObjectType.JWT.equals(jwt.getHeader().getType())
                    || !jwt.verify(new MACVerifier(key()))) {
                throw invalid();
            }
            JWTClaimsSet claims = jwt.getJWTClaimsSet();
            Date expiry = claims.getExpirationTime();
            Instant now = Instant.now();
            List<String> audience = claims.getAudience();
            String id = claims.getJWTID();
            if (!ISSUER.equals(claims.getIssuer()) || expiry == null || !expiry.toInstant().isAfter(now)
                    || claims.getIssueTime() == null || claims.getIssueTime().toInstant().isAfter(now)
                    || audience.size() != 1 || !Set.of("user", "admin").contains(audience.get(0))
                    || id == null) {
                throw invalid();
            }
            long userId = Long.parseLong(claims.getSubject());
            ActiveSession registered = active.get(id);
            if (userId <= 0 || registered == null || registered.userId() != userId
                    || !registered.expires().isAfter(now)) {
                throw invalid();
            }
            return new Session(userId, audience.get(0), id);
        } catch (ParseException | JOSEException | NumberFormatException exception) {
            throw invalid();
        }
    }

    public void revoke(Session session) {
        active.remove(session.id());
    }

    /**
     * 注销指定账号的所有有效会话，用于改密或封禁账号。
     *
     * @param userId 账号 ID
     */
    public void revokeUser(long userId) {
        active.entrySet().removeIf(item -> item.getValue().userId() == userId);
    }

    private byte[] key() {
        try {
            byte[] key = Base64.getDecoder().decode(encodedKey);
            if (key.length >= 32) {
                return key;
            }
        } catch (IllegalArgumentException ignored) {
            // 配置问题只返回通用提示。
        }
        throw unavailable();
    }

    private static AuthException unavailable() {
        return new AuthException(HttpStatus.SERVICE_UNAVAILABLE, "登录服务尚未配置");
    }

    private static AuthException invalid() {
        return new AuthException(HttpStatus.UNAUTHORIZED, "请重新登录");
    }

    public record IssuedToken(String token, int expiresIn) {}
    public record Session(long userId, String audience, String id) {}
    private record ActiveSession(long userId, Instant expires) {}
}
