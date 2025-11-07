package sentia.aryamba.clinic_mgmt.modules.session.services;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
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

    public AuthToken generateAuthTokenForStaff(StaffEntity staffEntity, StaffLoginSessionEntity sessionEntity) {
        StaffAccessTokenDetails payload = new StaffAccessTokenDetails(
                staffEntity.getFacilityId(),
                staffEntity.getBranchId(),
                staffEntity.getId(),
                sessionEntity.getId(),
                sessionEntity.getSessionId()
        );
        String json = toJson(payload);
        String encoded = Base64.getUrlEncoder().withoutPadding()
                .encodeToString(json.getBytes(StandardCharsets.UTF_8));

        AuthToken token = new AuthToken();
        token.setAccessToken(encoded);
        token.setType("Bearer");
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
            // Fallback for colon-separated tokens
            String[] parts = StringUtils.split(payload, ':');
            if (parts == null || (parts.length != 3 && parts.length != 5)) {
                throw new IllegalArgumentException("invalid token payload", e);
            }
            try {
                Long facilityId = Long.valueOf(parts[0]);
                Long branchId = Long.valueOf(parts[1]);
                Long staffId = Long.valueOf(parts[2]);
                Long loginId = null;
                String loginSessionId = null;
                if (parts.length == 5) {
                    loginId = StringUtils.isBlank(parts[3]) ? null : Long.valueOf(parts[3]);
                    loginSessionId = StringUtils.trimToNull(parts[4]);
                }
                return new StaffAccessTokenDetails(facilityId, branchId, staffId, loginId, loginSessionId);
            } catch (NumberFormatException nfe) {
                throw new IllegalArgumentException("invalid token format", nfe);
            }
        }
    }

    public StaffAccessTokenDetails decodeFromAuthHeader(String authorizationHeader) {
        if (StringUtils.isBlank(authorizationHeader)) {
            throw new IllegalArgumentException("Authorization header is required");
        }
        String prefix = "Bearer ";
        if (!StringUtils.startsWithIgnoreCase(authorizationHeader, prefix)) {
            throw new IllegalArgumentException("Invalid Authorization header");
        }
        String token = authorizationHeader.substring(prefix.length()).trim();
        return decode(token);
    }

    private String toJson(Object o) {
        try {
            return objectMapper.writeValueAsString(o);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize object to JSON", e);
        }
    }
}
