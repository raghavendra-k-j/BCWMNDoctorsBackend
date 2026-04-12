package sentia.aryamba.clinic_mgmt.modules.authentication.services;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import sentia.aryamba.clinic_mgmt.config.AuthConfig;
import sentia.aryamba.clinic_mgmt.modules.session.entities.LoginSessionEntity;
import sentia.aryamba.clinic_mgmt.modules.session.models.AuthToken;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthTokenServiceTest {

    private static final String SIGNING_KEY = "wmndoctors_secure_jwt_secret_key_2026_change_in_prod";

    @Mock
    private AuthConfigHelper authConfigHelper;

    @Test
    void generateToken_prefersPersistedSessionExpiry() {
        AuthConfig authConfig = authConfig();
        AuthTokenService service = new AuthTokenService(authConfig, authConfigHelper);
        StaffEntity staff = new StaffEntity();
        staff.setStaffId(77L);
        staff.setFacilityId(303L);
        staff.setRoleId(9L);
        LoginSessionEntity session = new LoginSessionEntity();
        LocalDateTime expiresAt = LocalDateTime.now().plusMinutes(15);
        session.setSessionId(1001L);
        session.setSecretKey("persisted-secret");
        session.setExpiresAt(expiresAt);

        AuthToken authToken = service.generateToken(staff, session);
        Claims claims = parseClaims(authToken);

        Instant expectedExpiry = expiresAt.atZone(ZoneId.systemDefault()).toInstant();
        long deltaSeconds = Math.abs(claims.getExpiration().toInstant().getEpochSecond() - expectedExpiry.getEpochSecond());
        assertTrue(deltaSeconds <= 1);
    }

    @Test
    void generateToken_usesFacilityConfiguredTtlWhenSessionExpiryMissing() {
        AuthConfig authConfig = authConfig();
        AuthTokenService service = new AuthTokenService(authConfig, authConfigHelper);
        StaffEntity staff = new StaffEntity();
        staff.setStaffId(88L);
        staff.setFacilityId(404L);
        staff.setRoleId(10L);
        LoginSessionEntity session = new LoginSessionEntity();
        session.setSessionId(1002L);
        session.setSecretKey("fallback-secret");
        Instant before = Instant.now();

        when(authConfigHelper.getSessionTtl(404L, UserType.STAFF)).thenReturn(java.time.Duration.ofMinutes(30));

        AuthToken authToken = service.generateToken(staff, session);
        Claims claims = parseClaims(authToken);
        Instant after = Instant.now();

        verify(authConfigHelper).getSessionTtl(404L, UserType.STAFF);
        assertTrue(!claims.getExpiration().toInstant().isBefore(before.plusSeconds(30 * 60 - 1)));
        assertTrue(!claims.getExpiration().toInstant().isAfter(after.plusSeconds(30 * 60 + 1)));
    }

    private AuthConfig authConfig() {
        AuthConfig authConfig = new AuthConfig();
        ReflectionTestUtils.setField(authConfig, "jwtSigningKey", SIGNING_KEY);
        ReflectionTestUtils.setField(authConfig, "jwtIssuer", "wmndoctors");
        return authConfig;
    }

    private Claims parseClaims(AuthToken authToken) {
        return Jwts.parserBuilder()
                .setSigningKey(Keys.hmacShaKeyFor(SIGNING_KEY.getBytes(StandardCharsets.UTF_8)))
                .build()
                .parseClaimsJws(authToken.getAccessToken())
                .getBody();
    }
}
