package sentia.aryamba.clinic_mgmt.modules.authentication.services;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.modules.authentication.constants.AuthConfigKeys;
import sentia.aryamba.clinic_mgmt.modules.configmgmt.services.ConfigService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;

import java.time.Duration;

@Slf4j
@Service
@RequiredArgsConstructor
@Validated
public class AuthConfigHelper {

    private static final int DEFAULT_STAFF_SESSION_TTL_MINUTES = 720;
    private static final int DEFAULT_PATIENT_SESSION_TTL_MINUTES = 1440;

    private final ConfigService configService;

    //#region Session Configuration

    /**
     * Gets the session TTL in minutes for staff logins.
     * Default: 720 minutes (12 hours)
     */
    public int getStaffSessionTtlMinutes(@NotNull Long facilityId) {
        int minutes = configService
                .getIntegerValue(facilityId, AuthConfigKeys.AUTH_STAFF_SESSION_TTL_MINUTES)
                .orElse(DEFAULT_STAFF_SESSION_TTL_MINUTES);
        return requirePositiveMinutes(minutes, facilityId, AuthConfigKeys.AUTH_STAFF_SESSION_TTL_MINUTES);
    }

    /**
     * Gets the session TTL in minutes for patient logins.
     * Default: 1440 minutes (24 hours)
     */
    public int getPatientSessionTtlMinutes(@NotNull Long facilityId) {
        int minutes = configService
                .getIntegerValue(facilityId, AuthConfigKeys.AUTH_PATIENT_SESSION_TTL_MINUTES)
                .orElse(DEFAULT_PATIENT_SESSION_TTL_MINUTES);
        return requirePositiveMinutes(minutes, facilityId, AuthConfigKeys.AUTH_PATIENT_SESSION_TTL_MINUTES);
    }

    /**
     * Gets the session TTL in minutes for the given user type.
     * Default: 720 minutes for staff, 1440 minutes for patients
     */
    public int getSessionTtlMinutes(@NotNull Long facilityId, @NotNull UserType userType) {
        if (userType.isStaff()) {
            return getStaffSessionTtlMinutes(facilityId);
        } else if (userType.isPatient()) {
            return getPatientSessionTtlMinutes(facilityId);
        } else {
            throw new IllegalArgumentException("Invalid user type: " + userType);
        }
    }

    /**
     * Gets the session TTL as a duration for staff logins.
     * Default: 12 hours
     */
    public Duration getStaffSessionTtl(@NotNull Long facilityId) {
        return Duration.ofMinutes(getStaffSessionTtlMinutes(facilityId));
    }

    /**
     * Gets the session TTL as a duration for patient logins.
     * Default: 24 hours
     */
    public Duration getPatientSessionTtl(@NotNull Long facilityId) {
        return Duration.ofMinutes(getPatientSessionTtlMinutes(facilityId));
    }

    /**
     * Gets the session TTL as a duration for the given user type.
     * Default: 12 hours for staff, 24 hours for patients
     */
    public Duration getSessionTtl(@NotNull Long facilityId, @NotNull UserType userType) {
        return Duration.ofMinutes(getSessionTtlMinutes(facilityId, userType));
    }

    //#endregion

    //#region Helpers

    /**
     * Validates that the configured TTL is a positive number of minutes.
     */
    private int requirePositiveMinutes(int minutes, Long facilityId, String configKey) {
        if (minutes <= 0) {
            log.warn("Invalid session TTL minutes for facility {} and key {}: {}. Falling back to 1 minute.", facilityId, configKey, minutes);
            return 1;
        }
        return minutes;
    }

    //#endregion
}
