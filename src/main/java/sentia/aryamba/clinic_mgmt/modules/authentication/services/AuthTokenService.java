package sentia.aryamba.clinic_mgmt.modules.authentication.services;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.config.AuthConfig;
import sentia.aryamba.clinic_mgmt.config.PatientConfig;
import sentia.aryamba.clinic_mgmt.config.StaffConfig;
import sentia.aryamba.clinic_mgmt.modules.session.constants.LoginSessionConst;
import sentia.aryamba.clinic_mgmt.modules.session.entities.LoginSessionEntity;
import sentia.aryamba.clinic_mgmt.modules.session.models.AccessTokenDetails;
import sentia.aryamba.clinic_mgmt.modules.session.models.AuthToken;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.UserEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

/**
 * Service responsible for generating and decoding JWT authentication tokens.
 * Code Review: DONE
 */
@Service
@RequiredArgsConstructor
@Validated
public class AuthTokenService {

    private static final String AUTH_SCHEME = "Bearer";
    private static final String AUTH_PREFIX = AUTH_SCHEME + " ";

    private final AuthConfig authConfig;
    private final StaffConfig staffConfig;
    private final PatientConfig patientConfig;

    /**
     * Generates a JWT authentication token for a user.
     *
     * @param userEntity    The user entity (StaffEntity or PatientEntity).
     * @param sessionEntity The login session entity.
     * @return An {@link AuthToken} containing the signed JWT and auth scheme type.
     */
    public AuthToken generateToken(@NotNull UserEntity userEntity, @NotNull LoginSessionEntity sessionEntity) {
        String userId = userEntity.getUserId();
        UserType userType = userEntity.getUserType();
        Long facilityId = userEntity.getFacilityId();

        Date now = new Date();
        Date expiry = computeTokenExpiryDate(sessionEntity, now, userType);

        var jwtBuilder = Jwts.builder()
                .setIssuer(authConfig.getJwtIssuer())
                .setSubject(userId)
                .setIssuedAt(now)
                .setExpiration(expiry)
                .claim(LoginSessionConst.CLAIM_USER_TYPE, userType.name())
                .claim(LoginSessionConst.CLAIM_FACILITY_ID, facilityId)
                .claim(LoginSessionConst.CLAIM_USER_ID, userId)
                .claim(LoginSessionConst.CLAIM_SESSION_ID, sessionEntity.getSessionId())
                .claim(LoginSessionConst.CLAIM_SESSION_SECRET, sessionEntity.getSecretKey());

        // Include staff role ID claim for staff users
        if (UserType.STAFF.equals(userType) && userEntity instanceof StaffEntity staffEntity) {
            jwtBuilder.claim(LoginSessionConst.CLAIM_STAFF_ROLE_ID, staffEntity.getRoleId());
        }

        String accessToken = jwtBuilder
                .signWith(Keys.hmacShaKeyFor(authConfig.getJwtSigningKey().getBytes(StandardCharsets.UTF_8)))
                .compact();

        AuthToken token = new AuthToken();
        token.setAccessToken(accessToken);
        token.setType(AUTH_SCHEME);
        return token;
    }

    /**
     * Computes the token expiry date based on the session entity and user type.
     * If the session entity has an explicit expiry time, it uses that. Otherwise,
     * it calculates the expiry by adding the configured TTL for the user type to the current time.
     */
    private Date computeTokenExpiryDate(LoginSessionEntity sessionEntity, Date now, UserType userType) {
        LocalDateTime sessionExpiry = sessionEntity.getExpiresAt();
        if (sessionExpiry != null) {
            return Date.from(sessionExpiry.atZone(ZoneId.systemDefault()).toInstant());
        }
        long ttlMillis = UserType.STAFF.equals(userType) ? staffConfig.getSessionTtl().toMillis() : patientConfig.getSessionTtl().toMillis();
        return new Date(now.getTime() + ttlMillis);
    }

    /**
     * Extracts and validates the token from an HTTP Authorization header.
     *
     * @param authorizationHeader The full Authorization header value (e.g., "Bearer <token>").
     * @return The decoded {@link AccessTokenDetails}.
     * @throws IllegalArgumentException if the header is missing, malformed, or the token is invalid.
     */
    public AccessTokenDetails decodeFromAuthHeader(@NotNull String authorizationHeader) {
        if (!StringUtils.startsWithIgnoreCase(authorizationHeader, AUTH_PREFIX)) {
            throw new IllegalArgumentException("Invalid Authorization header format. Expected: " + AUTH_SCHEME + " <token>");
        }
        String token = authorizationHeader.substring(AUTH_PREFIX.length()).trim();
        if (StringUtils.isBlank(token)) {
            throw new IllegalArgumentException("Authorization token is missing");
        }

        try {
            Jws<Claims> jws = Jwts.parserBuilder()
                    .setSigningKey(Keys.hmacShaKeyFor(authConfig.getJwtSigningKey().getBytes(StandardCharsets.UTF_8)))
                    .requireIssuer(authConfig.getJwtIssuer())
                    .build()
                    .parseClaimsJws(token);

            Claims claims = jws.getBody();

            String userTypeStr = claims.get(LoginSessionConst.CLAIM_USER_TYPE, String.class);
            UserType userType = UserType.requireFromValue(userTypeStr);
            String userId = claims.get(LoginSessionConst.CLAIM_USER_ID, String.class);

            String secretKey = claims.get(LoginSessionConst.CLAIM_SESSION_SECRET, String.class);
            Long roleId = null;
            if (UserType.STAFF.equals(userType)) {
                roleId = claims.get(LoginSessionConst.CLAIM_STAFF_ROLE_ID, Long.class);
            }

            // Build AccessTokenDetails from claims
            AccessTokenDetails accessTokenDetails = new AccessTokenDetails(
                    userType,
                    claims.get(LoginSessionConst.CLAIM_FACILITY_ID, Long.class),
                    userId,
                    claims.get(LoginSessionConst.CLAIM_SESSION_ID, Long.class),
                    secretKey,
                    roleId
            );

            if (accessTokenDetails.isStaff()) {
                accessTokenDetails.setStaffRoleId(claims.get(LoginSessionConst.CLAIM_STAFF_ROLE_ID, Long.class));
            }
            return accessTokenDetails;

        } catch (JwtException | IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid JWT token", e);
        }
    }
}
