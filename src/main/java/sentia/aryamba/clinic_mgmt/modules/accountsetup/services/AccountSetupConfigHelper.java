package sentia.aryamba.clinic_mgmt.modules.accountsetup.services;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.constants.AccountSetupKeys;
import sentia.aryamba.clinic_mgmt.modules.configmgmt.services.ConfigService;

/**
 * Reads account setup verification flags from facility configuration.
 * Exposes typed helper methods used by account setup services.
 */
@Service
@RequiredArgsConstructor
@Validated
public class AccountSetupConfigHelper {

    private final ConfigService configService;
    private static final long DEFAULT_OTP_RESEND_COOLDOWN_SECONDS = 60L;

    public boolean getStaffMustVerifyEmail(@NotNull Long facilityId) {
        return configService.getBooleanValue(facilityId, AccountSetupKeys.STAFF_MUST_VERIFY_EMAIL).orElse(true);
    }

    public boolean getStaffMustVerifyPhone(@NotNull Long facilityId) {
        return configService.getBooleanValue(facilityId, AccountSetupKeys.STAFF_MUST_VERIFY_PHONE).orElse(false);
    }

    public boolean getPatientMustVerifyEmail(@NotNull Long facilityId) {
        return configService.getBooleanValue(facilityId, AccountSetupKeys.PATIENT_MUST_VERIFY_EMAIL).orElse(true);
    }

    public boolean getPatientMustVerifyPhone(@NotNull Long facilityId) {
        return configService.getBooleanValue(facilityId, AccountSetupKeys.PATIENT_MUST_VERIFY_PHONE).orElse(true);
    }

    public long getOtpResendCooldownSeconds(@NotNull Long facilityId) {
        return configService.getLongValue(
                facilityId,
                AccountSetupKeys.OTP_RESEND_COOLDOWN_SECONDS,
                DEFAULT_OTP_RESEND_COOLDOWN_SECONDS
        );
    }
}
