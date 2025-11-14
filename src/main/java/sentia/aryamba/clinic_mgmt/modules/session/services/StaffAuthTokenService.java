package sentia.aryamba.clinic_mgmt.modules.session.services;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.config.StaffConfig;
import sentia.aryamba.clinic_mgmt.modules.session.entities.StaffLoginSessionEntity;
import sentia.aryamba.clinic_mgmt.modules.session.models.AuthToken;
import sentia.aryamba.clinic_mgmt.modules.session.models.StaffAccessTokenDetails;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

@Service
@RequiredArgsConstructor
public class StaffAuthTokenService {

    private final ObjectMapper objectMapper;
    private final StaffConfig staffConfig;

    public AuthToken generateAuthTokenForStaff(StaffEntity staffEntity, StaffLoginSessionEntity sessionEntity) {
        StaffAccessTokenDetails payload = new StaffAccessTokenDetails(
                staffEntity.getFacilityId(),
                staffEntity.getBranchId(),
                staffEntity.getStaffId(),
                sessionEntity.getSessionId(),
                sessionEntity.getSecretKey()
        );

        String json = toJson(payload);
        String encoded = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(json.getBytes(StandardCharsets.UTF_8));

        AuthToken token = new AuthToken();
        token.setAccessToken(encoded);
        token.setType(resolveAuthScheme());
        return token;
    }

    public StaffAccessTokenDetails decode(String accessToken) {
        if (StringUtils.isBlank(accessToken)) {
            throw new IllegalArgumentException("access token is required");
        }

        byte[] decoded = Base64.getUrlDecoder().decode(accessToken);
        String payload = new String(decoded, StandardCharsets.UTF_8);

        try {
            return objectMapper.readValue(payload, StaffAccessTokenDetails.class);
        } catch (Exception e) {
            // Fallback for colon-separated legacy tokens:
            // facilityId:branchId:staffId[:sessionId:sessionSecretKey]
            String[] parts = StringUtils.split(payload, ':');
            if (parts == null || (parts.length != 3 && parts.length != 5)) {
                throw new IllegalArgumentException("invalid token payload", e);
            }

            try {
                Long facilityId = Long.valueOf(parts[0]);
                Long branchId = Long.valueOf(parts[1]);
                Long staffId = Long.valueOf(parts[2]);

                Long sessionId = null;
                String sessionSecretKey = null;

                if (parts.length == 5) {
                    sessionId = StringUtils.isBlank(parts[3]) ? null : Long.valueOf(parts[3]);
                    sessionSecretKey = StringUtils.trimToNull(parts[4]);
                }

                return new StaffAccessTokenDetails(facilityId, branchId, staffId, sessionId, sessionSecretKey);
            } catch (NumberFormatException nfe) {
                throw new IllegalArgumentException("invalid token format", nfe);
            }
        }
    }

    public StaffAccessTokenDetails decodeFromAuthHeader(String authorizationHeader) {
        if (StringUtils.isBlank(authorizationHeader)) {
            throw new IllegalArgumentException("Authorization header is required");
        }

        String prefix = resolveAuthHeaderPrefix();
        if (!StringUtils.startsWithIgnoreCase(authorizationHeader, prefix)) {
            throw new IllegalArgumentException("Invalid Authorization header");
        }

        String token = authorizationHeader.substring(prefix.length()).trim();
        if (StringUtils.isBlank(token)) {
            throw new IllegalArgumentException("Authorization token is missing");
        }

        return decode(token);
    }

    private String toJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize object to JSON", e);
        }
    }

    private String resolveAuthHeaderPrefix() {
        // Ensure we always have a usable prefix; default to "Bearer "
        String configured = StringUtils.trimToNull(staffConfig.getAuthHeaderPrefix());
        return (configured != null) ? configured : "Bearer ";
    }

    private String resolveAuthScheme() {
        // Try to infer scheme from prefix ("Bearer xxx", "Token xxx", etc.)
        String prefix = resolveAuthHeaderPrefix().trim();
        int spaceIdx = prefix.indexOf(' ');
        if (spaceIdx > 0) {
            return prefix.substring(0, spaceIdx);
        }
        return prefix.isEmpty() ? "Bearer" : prefix;
    }
}
