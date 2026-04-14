package sentia.aryamba.clinic_mgmt.modules.accountsetup.services;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.constants.AccountSetupKeys;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.models.AccountSetupBackoffPolicy;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.models.AccountSetupRateLimitAction;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.models.AccountSetupRateLimitPolicy;
import sentia.aryamba.clinic_mgmt.modules.configmgmt.services.ConfigService;
import sentia.aryamba.clinic_mgmt.modules.otpsession.enums.OtpDeliveryChannel;

import java.util.Map;

/**
 * Typed facade over facility configuration used by the account-setup flow.
 * This keeps raw config keys and default values out of the endpoint services.
 */
@Service
@RequiredArgsConstructor
@Validated
public class AccountSetupConfigHelper {

    /** Default OTP lifetime when a facility has not overridden the setting. */
    public static final int DEFAULT_ACCOUNT_SETUP_OTP_CODE_EXPIRY_MINUTES = 10;
    /** Minimum wait before a resend request is allowed on the same OTP session. */
    private static final long DEFAULT_OTP_RESEND_COOLDOWN_SECONDS = 60L;
    /** Fallback mobile channel when a facility has not chosen SMS vs WhatsApp. */
    private static final OtpDeliveryChannel DEFAULT_PHONE_VERIFICATION_CHANNEL = OtpDeliveryChannel.SMS;
    /** Maximum age of an account-setup page before it must be restarted. */
    private static final int DEFAULT_ACCOUNT_SETUP_SESSION_EXPIRY_MINUTES = 60;
    /** Maximum number of incorrect verification-code submissions per OTP session. */
    private static final int DEFAULT_OTP_MAX_RETRY_ATTEMPTS = 5;
    /** Default quota policy for starting account setup by identifier lookup. */
    private static final AccountSetupRateLimitPolicy DEFAULT_INIT_RATE_LIMIT_POLICY = new AccountSetupRateLimitPolicy(10, 5, 30, 15);
    /** Default quota policy for generating the first OTP in a verification step. */
    private static final AccountSetupRateLimitPolicy DEFAULT_VERIFICATION_INIT_RATE_LIMIT_POLICY = new AccountSetupRateLimitPolicy(12, 6, 36, 18);
    /** Default quota policy for resending OTP codes within an active verification step. */
    private static final AccountSetupRateLimitPolicy DEFAULT_VERIFICATION_RESEND_RATE_LIMIT_POLICY = new AccountSetupRateLimitPolicy(20, 10, 60, 30);
    /** Default backoff progression shared by all account-setup limiter actions. */
    private static final AccountSetupBackoffPolicy DEFAULT_BACKOFF_POLICY = new AccountSetupBackoffPolicy(1, 300, 900, 86400);

    private final ConfigService configService;

    /** Returns whether staff must verify email before moving past the email step. */
    public boolean getStaffMustVerifyEmail(@NotNull Long facilityId) {
        return configService.getBooleanValue(facilityId, AccountSetupKeys.STAFF_MUST_VERIFY_EMAIL).orElse(true);
    }

    /** Returns whether staff must verify phone before moving past the phone step. */
    public boolean getStaffMustVerifyPhone(@NotNull Long facilityId) {
        return configService.getBooleanValue(facilityId, AccountSetupKeys.STAFF_MUST_VERIFY_PHONE).orElse(true);
    }

    /** Returns whether patients must verify email before moving past the email step. */
    public boolean getPatientMustVerifyEmail(@NotNull Long facilityId) {
        return configService.getBooleanValue(facilityId, AccountSetupKeys.PATIENT_MUST_VERIFY_EMAIL).orElse(false);
    }

    /** Returns whether patients must verify phone before moving past the phone step. */
    public boolean getPatientMustVerifyPhone(@NotNull Long facilityId) {
        return configService.getBooleanValue(facilityId, AccountSetupKeys.PATIENT_MUST_VERIFY_PHONE).orElse(true);
    }

    /** Returns whether staff may replace an existing secondary email during setup. */
    public boolean getStaffSecondaryEmailEditAllowed(@NotNull Long facilityId) {
        return configService.getBooleanValue(facilityId, AccountSetupKeys.STAFF_SECONDARY_EMAIL_EDIT_ALLOWED).orElse(false);
    }

    /** Returns whether staff may replace an existing secondary phone during setup. */
    public boolean getStaffSecondaryPhoneEditAllowed(@NotNull Long facilityId) {
        return configService.getBooleanValue(facilityId, AccountSetupKeys.STAFF_SECONDARY_PHONE_EDIT_ALLOWED).orElse(false);
    }

    /** Returns whether patients may replace an existing secondary email during setup. */
    public boolean getPatientSecondaryEmailEditAllowed(@NotNull Long facilityId) {
        return configService.getBooleanValue(facilityId, AccountSetupKeys.PATIENT_SECONDARY_EMAIL_EDIT_ALLOWED).orElse(false);
    }

    /** Returns whether patients may replace an existing secondary phone during setup. */
    public boolean getPatientSecondaryPhoneEditAllowed(@NotNull Long facilityId) {
        return configService.getBooleanValue(facilityId, AccountSetupKeys.PATIENT_SECONDARY_PHONE_EDIT_ALLOWED).orElse(false);
    }

    /** Returns the resend cooldown applied to OTP resend requests. */
    public long getOtpResendCooldownSeconds(@NotNull Long facilityId) {
        return configService.getLongValue(facilityId, AccountSetupKeys.OTP_RESEND_COOLDOWN_SECONDS, DEFAULT_OTP_RESEND_COOLDOWN_SECONDS);
    }

    /** Returns the maximum incorrect verification-code attempts per OTP session. */
    public int getOtpMaxRetryAttempts(@NotNull Long facilityId) {
        return configService.getIntegerValue(facilityId, AccountSetupKeys.OTP_MAX_RETRY_ATTEMPTS, DEFAULT_OTP_MAX_RETRY_ATTEMPTS);
    }

    /**
     * Returns the default mobile OTP channel for staff phone verification.
     */
    public OtpDeliveryChannel getStaffDefaultPhoneVerificationChannel(@NotNull Long facilityId) {
        String channelValue = configService.getStringValue(facilityId, AccountSetupKeys.STAFF_DEFAULT_PHONE_VERIFICATION_CHANNEL, DEFAULT_PHONE_VERIFICATION_CHANNEL.getValue());
        OtpDeliveryChannel channel = OtpDeliveryChannel.requireFromValue(channelValue);
        if (!channel.isMobileChannel()) {
            throw new IllegalArgumentException(String.format("Staff default phone verification channel must be a mobile channel (SMS or WHATSAPP), not: %s", channel));
        }
        return channel;
    }

    /**
     * Returns the default mobile OTP channel for patient phone verification.
     */
    public OtpDeliveryChannel getPatientDefaultPhoneVerificationChannel(@NotNull Long facilityId) {
        String channelValue = configService.getStringValue(facilityId, AccountSetupKeys.PATIENT_DEFAULT_PHONE_VERIFICATION_CHANNEL, DEFAULT_PHONE_VERIFICATION_CHANNEL.getValue());
        OtpDeliveryChannel channel = OtpDeliveryChannel.requireFromValue(channelValue);
        if (!channel.isMobileChannel()) {
            throw new IllegalArgumentException(String.format("Patient default phone verification channel must be a mobile channel (SMS or WHATSAPP), not: %s", channel));
        }
        return channel;
    }

    /**
     * Returns how long an account-setup page remains active before it expires.
     */
    public int getAccountSetupSessionExpiryMinutes(@NotNull Long facilityId) {
        return configService.getIntegerValue(facilityId, AccountSetupKeys.ACCOUNT_SETUP_SESSION_EXPIRY_MINUTES, DEFAULT_ACCOUNT_SETUP_SESSION_EXPIRY_MINUTES);
    }

    /**
     * Returns how long a generated verification code remains valid.
     */
    public int getAccountSetupOtpExpiryMinutes(@NotNull Long facilityId) {
        return configService.getIntegerValue(facilityId, AccountSetupKeys.ACCOUNT_SETUP_OTP_CODE_EXPIRY_MINUTES, DEFAULT_ACCOUNT_SETUP_OTP_CODE_EXPIRY_MINUTES);
    }

    /**
     * Returns the quota policy for the requested account-setup action with facility overrides applied.
     */
    public AccountSetupRateLimitPolicy getRateLimitPolicy(@NotNull Long facilityId, @NotNull AccountSetupRateLimitAction action) {
        return switch (action) {
            case INIT ->
                    getRateLimitPolicy(facilityId, AccountSetupKeys.INIT_RATE_LIMIT_POLICY, DEFAULT_INIT_RATE_LIMIT_POLICY);
            case VERIFICATION_INIT ->
                    getRateLimitPolicy(facilityId, AccountSetupKeys.VERIFICATION_INIT_RATE_LIMIT_POLICY, DEFAULT_VERIFICATION_INIT_RATE_LIMIT_POLICY);
            case VERIFICATION_RESEND ->
                    getRateLimitPolicy(facilityId, AccountSetupKeys.VERIFICATION_RESEND_RATE_LIMIT_POLICY, DEFAULT_VERIFICATION_RESEND_RATE_LIMIT_POLICY);
        };
    }

    /**
     * Returns the block escalation policy for the requested account-setup action with facility overrides applied.
     */
    public AccountSetupBackoffPolicy getBackoffPolicy(@NotNull Long facilityId, @NotNull AccountSetupRateLimitAction action) {
        return switch (action) {
            case INIT -> getBackoffPolicy(facilityId, AccountSetupKeys.INIT_BACKOFF_POLICY);
            case VERIFICATION_INIT -> getBackoffPolicy(facilityId, AccountSetupKeys.VERIFICATION_INIT_BACKOFF_POLICY);
                    case VERIFICATION_RESEND ->
                    getBackoffPolicy(facilityId, AccountSetupKeys.VERIFICATION_RESEND_BACKOFF_POLICY);
        };
    }

    /**
     * Reads a JSON-like config map and merges missing fields with the supplied defaults.
     */
    private AccountSetupRateLimitPolicy getRateLimitPolicy(Long facilityId, String configKey, AccountSetupRateLimitPolicy defaultPolicy) {
        Map<String, Object> configMap = configService.getMap(facilityId, configKey).orElse(Map.of());
        return new AccountSetupRateLimitPolicy(ConfigService.parseIntOrDefault(configMap.get("hourlyIpMaxRequests"), defaultPolicy.getHourlyIpMaxRequests()), ConfigService.parseIntOrDefault(configMap.get("hourlyFingerprintMaxRequests"), defaultPolicy.getHourlyFingerprintMaxRequests()), ConfigService.parseIntOrDefault(configMap.get("dailyIpMaxRequests"), defaultPolicy.getDailyIpMaxRequests()), ConfigService.parseIntOrDefault(configMap.get("dailyFingerprintMaxRequests"), defaultPolicy.getDailyFingerprintMaxRequests()));
    }

    /**
     * Reads a JSON-like config map and merges missing fields with the shared backoff defaults.
     */
    private AccountSetupBackoffPolicy getBackoffPolicy(Long facilityId, String configKey) {
        Map<String, Object> configMap = configService.getMap(facilityId, configKey).orElse(Map.of());
        return new AccountSetupBackoffPolicy(ConfigService.parseIntOrDefault(configMap.get("fixedAttempts"), DEFAULT_BACKOFF_POLICY.getFixedAttempts()), ConfigService.parseLongOrDefault(configMap.get("fixedIntervalSeconds"), DEFAULT_BACKOFF_POLICY.getFixedIntervalSeconds()), ConfigService.parseLongOrDefault(configMap.get("exponentialBaseSeconds"), DEFAULT_BACKOFF_POLICY.getExponentialBaseSeconds()), ConfigService.parseLongOrDefault(configMap.get("exponentialMaxSeconds"), DEFAULT_BACKOFF_POLICY.getExponentialMaxSeconds()));
    }

}
