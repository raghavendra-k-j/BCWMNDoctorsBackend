package sentia.aryamba.clinic_mgmt.modules.appointments.meeting;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.config.ZoomConfig;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.Map;

@RequiredArgsConstructor
@Service
@Validated
public class ZoomTokenGenerator {

    private final ZoomConfig zoomConfig;

    /**
     * Generates a JWT token for Zoom Video SDK sessions based on the provided request parameters.
     * Code Review: COMPLETED
     */
    public String generateMeetingToken(
            @NotBlank String sessionId,
            @NotNull ZoomRoleType roleType,
            @NotBlank String userIdentity,
            @NotNull LocalDateTime exp
    ) {
        Assert.isTrue(sessionId.length() <= zoomConfig.getSessionNameMaxLength(), () -> "Session topic length exceeds max allowed: " + zoomConfig.getSessionNameMaxLength());

        Instant now = Instant.now();
        long iat = now.getEpochSecond();
        Assert.notNull(exp, "Expiration time (exp) must not be null");
        long expEpoch = exp.toEpochSecond(ZoneOffset.UTC);

        Assert.isTrue(expEpoch >= iat + zoomConfig.getMinExpirySeconds(), () -> "exp must be at least " + zoomConfig.getMinExpirySeconds() + " seconds after current time");
        Assert.isTrue(expEpoch <= iat + zoomConfig.getMaxExpirySeconds(), () -> "exp must be at most " + zoomConfig.getMaxExpirySeconds() + " seconds after current time");

        Map<String, Object> claims = new HashMap<>();
        claims.put("app_key", zoomConfig.getVideoSdkKey());
        claims.put("role_type", roleType.getValue());
        claims.put("tpc", sessionId.toLowerCase());
        claims.put("version", 1);
        claims.put("iat", iat);
        claims.put("exp", expEpoch);
        claims.put("user_identity", userIdentity);

        SecretKey key = Keys.hmacShaKeyFor(zoomConfig.getVideoSdkSecret().getBytes());

        return Jwts.builder()
                .setHeaderParam("typ", "JWT")
                .setClaims(claims)
                .signWith(key)
                .compact();
    }
}
