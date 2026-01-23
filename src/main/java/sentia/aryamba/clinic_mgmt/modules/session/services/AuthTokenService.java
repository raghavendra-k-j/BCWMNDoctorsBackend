package sentia.aryamba.clinic_mgmt.modules.session.services;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.config.AuthConfig;
import sentia.aryamba.clinic_mgmt.modules.auth.entity.User;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.session.constants.LoginSessionConst;
import sentia.aryamba.clinic_mgmt.modules.session.entities.LoginSessionEntity;
import sentia.aryamba.clinic_mgmt.modules.session.models.AccessTokenDetails;
import sentia.aryamba.clinic_mgmt.modules.session.models.AuthToken;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.ZoneId;
import java.util.Date;

/**
 * Service responsible for generating and decoding JWT authentication tokens.
 * <p>
 * This service handles:
 * <ul>
 *     <li>Generating signed JWTs for Staff and Patient logins.</li>
 *     <li>Validating JWT signatures and expiration.</li>
 *     <li>Extracting claims to rebuild {@link AccessTokenDetails}.</li>
 * </ul>
 * <p>
 * Uses HMAC-SHA algorithms for signing.
 */
@Service
@RequiredArgsConstructor
public class AuthTokenService {

    private final AuthConfig authConfig;

    private static final String AUTH_SCHEME = "Bearer";
    private static final String AUTH_PREFIX = AUTH_SCHEME + " ";

    /**
     * Default token expiry duration in milliseconds (24 hours).
     * Used as a fallback when the session entity has no expiry set.
     */
    private static final long DEFAULT_TOKEN_EXPIRY_MS = 86400000L; // 24 hours
    private final AccessTokenEnricher accessTokenEnricher;


    /**
     * Generates a JWT authentication token for a staff member.
     *
     * @param staffEntity   The staff member entity.
     * @param sessionEntity The login session entity.
     * @return An {@link AuthToken} containing the signed JWT and auth scheme type.
     */
    public AuthToken generateTokenForStaff(StaffEntity staffEntity, LoginSessionEntity sessionEntity) {
        String accessToken = createJwtToken(
                String.valueOf(staffEntity.getStaffId()),
                UserType.STAFF,
                staffEntity.getFacilityId(),
                staffEntity.getStaffId(),
                sessionEntity
        );

        AuthToken token = new AuthToken();
        token.setAccessToken(accessToken);
        token.setType(AUTH_SCHEME);
        return token;
    }

    /**
     * Generates a JWT authentication token for a patient.
     *
     * @param patientEntity The patient entity.
     * @param sessionEntity The login session entity.
     * @return An {@link AuthToken} containing the signed JWT and auth scheme type.
     */
    public AuthToken generateTokenForPatient(PatientEntity patientEntity, LoginSessionEntity sessionEntity) {
        String accessToken = createJwtToken(
                String.valueOf(patientEntity.getPatientId()),
                UserType.PATIENT,
                patientEntity.getFacilityId(),
                patientEntity.getPatientId(),
                sessionEntity
        );

        AuthToken token = new AuthToken();
        token.setAccessToken(accessToken);
        token.setType(AUTH_SCHEME);
        return token;
    }

    /**
     * Helper method to create a signed JWT token with standard and custom claims.
     *
     * @param subject       The subject of the token (User ID).
     * @param userType      The type of user (STAFF/PATIENT).
     * @param facilityId    The facility ID associated with the user/session.
     * @param userId        The user's ID.
     * @param sessionEntity The login session containing session ID and secret key.
     * @return A compact, URL-safe JWT string.
     */
    private String createJwtToken(String subject, UserType userType, Long facilityId, Long userId, LoginSessionEntity sessionEntity) {
        Date now = new Date();
        Date expiry = calculateExpiry(now, sessionEntity);

        return Jwts.builder()
                .setIssuer(authConfig.getJwtIssuer())
                .setSubject(subject)
                .setIssuedAt(now)
                .setExpiration(expiry)
                .claim(LoginSessionConst.CLAIM_USER_TYPE, userType.name())
                .claim(LoginSessionConst.CLAIM_FACILITY_ID, facilityId)
                .claim(LoginSessionConst.CLAIM_USER_ID, userId)
                .claim(LoginSessionConst.CLAIM_SESSION_ID, sessionEntity.getSessionId())
                .claim(LoginSessionConst.CLAIM_SESSION_SECRET, sessionEntity.getSecretKey())
                .signWith(getSigningKey())
                .compact();
    }

    /**
     * Helper method to create a signed JWT token with standard and custom claims.
     *
     * @param subject       The subject of the token (User ID).
     * @param userType      The type of user (STAFF/PATIENT).
     * @param facilityId    The facility ID associated with the user/session.
     * @param userId        The user's ID.
     * @param sessionEntity The login session containing session ID and secret key.
     * @return A compact, URL-safe JWT string.
     */
    private String createJwtToken(String subject, UserType userType, Long facilityId, String userId, LoginSessionEntity sessionEntity) {
        Date now = new Date();
        Date expiry = calculateExpiry(now, sessionEntity);

        return Jwts.builder()
                .setIssuer(authConfig.getJwtIssuer())
                .setSubject(subject)
                .setIssuedAt(now)
                .setExpiration(expiry)
                .claim(LoginSessionConst.CLAIM_USER_TYPE, userType.name())
                .claim(LoginSessionConst.CLAIM_FACILITY_ID, facilityId)
                .claim(LoginSessionConst.CLAIM_USER_ID, userId)
                .claim(LoginSessionConst.CLAIM_SESSION_ID, sessionEntity.getSessionId())
                .claim(LoginSessionConst.CLAIM_SESSION_SECRET, sessionEntity.getSecretKey())
                .signWith(getSigningKey())
                .compact();
    }


    /**
     * Decodes and validates a raw JWT access token string.
     *
     * @param accessToken The raw JWT string.
     * @return The decoded {@link AccessTokenDetails}.
     * @throws IllegalArgumentException if the token is invalid, expired, or tampered with.
     */
    public AccessTokenDetails decode(String accessToken) {
        if (StringUtils.isBlank(accessToken)) {
            throw new IllegalArgumentException("Access token is required");
        }

        try {
            Jws<Claims> jws = Jwts.parserBuilder()
                    .setSigningKey(getSigningKey())
                    .requireIssuer(authConfig.getJwtIssuer())
                    .build()
                    .parseClaimsJws(accessToken);

            Claims claims = jws.getBody();

            var userTypeStr = claims.get(LoginSessionConst.CLAIM_USER_TYPE, String.class);
            UserType userType = UserType.requireFromValue(userTypeStr);
            String userId = UserType.STAFF.equals(userType) ?
                    String.valueOf(claims.get(LoginSessionConst.CLAIM_USER_ID, Long.class)) :
                    claims.get(LoginSessionConst.CLAIM_USER_ID, String.class);
            return new AccessTokenDetails(
                    userType,
                    claims.get(LoginSessionConst.CLAIM_FACILITY_ID, Long.class),
                    userId,
                    claims.get(LoginSessionConst.CLAIM_SESSION_ID, Long.class)
            );

        } catch (JwtException | IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid JWT token", e);
        }
    }

    /**
     * Extracts and validates the token from an HTTP Authorization header.
     *
     * @param authorizationHeader The full Authorization header value (e.g., "{@value #AUTH_SCHEME} <token>").
     * @return The decoded {@link AccessTokenDetails}.
     * @throws IllegalArgumentException if the header is missing, malformed, or the token is invalid.
     */
    public AccessTokenDetails decodeFromAuthHeader(String authorizationHeader) {
        if (StringUtils.isBlank(authorizationHeader)) {
            throw new IllegalArgumentException("Authorization header is required");
        }

        if (!StringUtils.startsWithIgnoreCase(authorizationHeader, AUTH_PREFIX)) {
            throw new IllegalArgumentException("Invalid Authorization header format. Expected: " + AUTH_SCHEME + " <token>");
        }

        String token = authorizationHeader.substring(AUTH_PREFIX.length()).trim();
        if (StringUtils.isBlank(token)) {
            throw new IllegalArgumentException("Authorization token is missing");
        }

        AccessTokenDetails accessTokenDetails = decode(token);
        if (!accessTokenDetails.isPatient()) {
            accessTokenDetails = accessTokenEnricher.enrichWithRole(accessTokenDetails);

// ✅ Now you have role
            accessTokenDetails.getStaffRole();
        }
        return accessTokenDetails;
    }

    /**
     * Retrieves the HMAC-SHA signing key used for JWT signing.
     *
     * @return The {@link SecretKey} for signing.
     */
    private SecretKey getSigningKey() {
        byte[] keyBytes = authConfig.getJwtSigningKey().getBytes(StandardCharsets.UTF_8);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    /**
     * Calculates the expiration date for the token based on the session entity.
     * If session has no expiry, defaults to 24 hours from now.
     *
     * @param now           The current date/time.
     * @param sessionEntity The login session to check for expiry.
     * @return The calculated expiration {@link Date}.
     */
    private Date calculateExpiry(Date now, LoginSessionEntity sessionEntity) {
        if (sessionEntity.getExpiresAt() != null) {
            return Date.from(sessionEntity.getExpiresAt().atZone(ZoneId.systemDefault()).toInstant());
        }
        // Default expiry if not set on session (e.g. 24 hours) - fallback safety
        return new Date(now.getTime() + DEFAULT_TOKEN_EXPIRY_MS);
    }
}
