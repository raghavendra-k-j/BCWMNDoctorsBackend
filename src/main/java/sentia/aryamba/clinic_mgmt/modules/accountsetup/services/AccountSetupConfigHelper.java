package sentia.aryamba.clinic_mgmt.modules.accountsetup.services;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.constants.AccountSetupKeys;
import sentia.aryamba.clinic_mgmt.modules.configmgmt.services.ConfigService;
import sentia.aryamba.clinic_mgmt.modules.otpsession.enums.OtpDeliveryChannel;

/**
 * Reads account setup verification flags from facility configuration.
 * Exposes typed helper methods used by account setup services.
 */
@Service
@RequiredArgsConstructor
@Validated
public class AccountSetupConfigHelper {

    public static final int DEFAULT_ACCOUNT_SETUP_OTP_CODE_EXPIRY_MINUTES = 10;
    private static final long DEFAULT_OTP_RESEND_COOLDOWN_SECONDS = 60L;
    private static final OtpDeliveryChannel DEFAULT_PHONE_VERIFICATION_CHANNEL = OtpDeliveryChannel.SMS;
    private static final int DEFAULT_ACCOUNT_SETUP_SESSION_EXPIRY_MINUTES = 60;
    private static final int DEFAULT_OTP_MAX_RETRY_ATTEMPTS = 5;
    private final ConfigService configService;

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


    public int getOtpMaxRetryAttempts(@NotNull Long facilityId) {
        return configService.getIntegerValue(
                facilityId,
                AccountSetupKeys.OTP_MAX_RETRY_ATTEMPTS,
                DEFAULT_OTP_MAX_RETRY_ATTEMPTS
        );
    }

    /**
     * Get the default phone verification channel for staff during account setup.
     * The channel must be a mobile channel (SMS or WHATSAPP), not EMAIL.
     *
     * @param facilityId The facility ID
     * @return The OTP delivery channel (SMS or WHATSAPP)
     * @throws IllegalArgumentException if the configured channel is not a mobile channel
     */
    public OtpDeliveryChannel getStaffDefaultPhoneVerificationChannel(@NotNull Long facilityId) {
        String channelValue = configService.getStringValue(
                facilityId,
                AccountSetupKeys.STAFF_DEFAULT_PHONE_VERIFICATION_CHANNEL,
                DEFAULT_PHONE_VERIFICATION_CHANNEL.getValue()
        );
        OtpDeliveryChannel channel = OtpDeliveryChannel.requireFromValue(channelValue);
        if (!channel.isMobileChannel()) {
            throw new IllegalArgumentException(
                    String.format("Staff default phone verification channel must be a mobile channel (SMS or WHATSAPP), not: %s", channel)
            );
        }
        return channel;
    }

    /**
     * Get the default phone verification channel for patients during account setup.
     * The channel must be a mobile channel (SMS or WHATSAPP), not EMAIL.
     *
     * @param facilityId The facility ID
     * @return The OTP delivery channel (SMS or WHATSAPP)
     * @throws IllegalArgumentException if the configured channel is not a mobile channel
     */
    public OtpDeliveryChannel getPatientDefaultPhoneVerificationChannel(@NotNull Long facilityId) {
        String channelValue = configService.getStringValue(
                facilityId,
                AccountSetupKeys.PATIENT_DEFAULT_PHONE_VERIFICATION_CHANNEL,
                DEFAULT_PHONE_VERIFICATION_CHANNEL.getValue()
        );
        OtpDeliveryChannel channel = OtpDeliveryChannel.requireFromValue(channelValue);
        if (!channel.isMobileChannel()) {
            throw new IllegalArgumentException(
                    String.format("Patient default phone verification channel must be a mobile channel (SMS or WHATSAPP), not: %s", channel)
            );
        }
        return channel;
    }

    /**
     * Get account setup session expiry time in minutes.
     * <p>
     * Code Review: COMPLETED
     *
     * @param facilityId The facility ID
     * @return Session expiry minutes
     */
    public int getAccountSetupSessionExpiryMinutes(@NotNull Long facilityId) {
        return configService.getIntegerValue(
                facilityId,
                AccountSetupKeys.ACCOUNT_SETUP_SESSION_EXPIRY_MINUTES,
                DEFAULT_ACCOUNT_SETUP_SESSION_EXPIRY_MINUTES
        );
    }

    /**
     * Get account setup OTP code expiry time in minutes.
     * This is the time window during which the OTP code is valid for verification after being generated.
     * <p>
     * Code Review: COMPLETED
     */
    public int getAccountSetupOtpExpiryMinutes(@NotNull Long facilityId) {
        return configService.getIntegerValue(
                facilityId,
                AccountSetupKeys.ACCOUNT_SETUP_OTP_CODE_EXPIRY_MINUTES,
                DEFAULT_ACCOUNT_SETUP_OTP_CODE_EXPIRY_MINUTES
        );
    }

}
