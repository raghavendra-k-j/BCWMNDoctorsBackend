package sentia.aryamba.clinic_mgmt.modules.meeting.services;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.config.ZoomConfig;
import sentia.aryamba.clinic_mgmt.modules.meeting.models.ZoomTokenReq;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.Map;

@RequiredArgsConstructor
@Service
@Validated
public class ZoomTokenGenerator {

    private final ZoomConfig zoomConfig;

    public String generateMeetingToken(@NotNull @Valid ZoomTokenReq req) {
        Assert.isTrue(req.getSessionId().length() <= zoomConfig.getSessionNameMaxLength(), () -> "Session topic length exceeds max allowed: " + zoomConfig.getSessionNameMaxLength());

        Instant now = Instant.now();
        long iat = now.getEpochSecond();
        Assert.notNull(req.getExp(), "Expiration time (exp) must not be null");
        long expEpoch = req.getExp().toEpochSecond(ZoneOffset.UTC);

        Assert.isTrue(expEpoch >= iat + zoomConfig.getMinExpirySeconds(), () -> "exp must be at least " + zoomConfig.getMinExpirySeconds() + " seconds after current time");
        Assert.isTrue(expEpoch <= iat + zoomConfig.getMaxExpirySeconds(), () -> "exp must be at most " + zoomConfig.getMaxExpirySeconds() + " seconds after current time");

        Map<String, Object> claims = new HashMap<>();
        claims.put("app_key", zoomConfig.getVideoSdkKey());
        claims.put("role_type", req.getRoleType().getValue());
        claims.put("tpc", req.getSessionId().toLowerCase());
        claims.put("version", 1);
        claims.put("iat", iat);
        claims.put("exp", expEpoch);
        claims.put("user_identity", req.getUserIdentity());

        SecretKey key = Keys.hmacShaKeyFor(zoomConfig.getVideoSdkSecret().getBytes());

        return Jwts.builder()
                .setHeaderParam("typ", "JWT")
                .setClaims(claims)
                .signWith(key)
                .compact();
    }
}
