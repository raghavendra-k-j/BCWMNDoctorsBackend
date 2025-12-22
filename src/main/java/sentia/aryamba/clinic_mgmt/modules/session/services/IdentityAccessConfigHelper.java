package sentia.aryamba.clinic_mgmt.modules.session.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.configmgmt.services.ConfigService;
import sentia.aryamba.clinic_mgmt.modules.messaging.core.models.Channels;
import sentia.aryamba.clinic_mgmt.modules.session.constants.IdentityAccessKeys;
import sentia.aryamba.clinic_mgmt.modules.verification.models.PhoneOtpChannel;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Service for managing Identity (Onboarding/Setup) and Access (Auth/Recovery) configurations.
 */
@Service
@RequiredArgsConstructor
public class IdentityAccessConfigHelper {

    private final ConfigService configService;

    //#region Staff Verification

    /**
     * Whether staff email verification is enabled.
     */
    public boolean getStaffEmailVerificationEnabled(Long facilityId) {
        return configService.getBooleanValue(facilityId, IdentityAccessKeys.KEY_STAFF_EMAIL_VERIFICATION_ENABLED).orElse(true);
    }

    /**
     * Whether staff email verification is mandatory.
     */
    public boolean getStaffEmailVerificationRequired(Long facilityId) {
        return configService.getBooleanValue(facilityId, IdentityAccessKeys.KEY_STAFF_EMAIL_VERIFICATION_REQUIRED).orElse(true);
    }

    /**
     * Whether staff phone verification is enabled.
     */
    public boolean getStaffPhoneVerificationEnabled(Long facilityId) {
        return configService.getBooleanValue(facilityId, IdentityAccessKeys.KEY_STAFF_PHONE_VERIFICATION_ENABLED).orElse(true);
    }

    /**
     * Whether staff phone verification is mandatory.
     */
    public boolean getStaffPhoneVerificationRequired(Long facilityId) {
        return configService.getBooleanValue(facilityId, IdentityAccessKeys.KEY_STAFF_PHONE_VERIFICATION_REQUIRED).orElse(true);
    }

    /**
     * Allowed OTP delivery channels for staff phone verification.
     */
    public List<PhoneOtpChannel> getStaffPhoneVerificationOtpChannels(Long facilityId) {
        return configService.getList(facilityId, IdentityAccessKeys.KEY_STAFF_PHONE_VERIFICATION_OTP_CHANNELS)
                .map(list -> list.stream().map(Object::toString).map(PhoneOtpChannel::valueOf).collect(Collectors.toList()))
                .orElse(List.of(PhoneOtpChannel.SMS, PhoneOtpChannel.WHATSAPP));
    }
    //#endregion

    //#region Patient Verification

    /**
     * Whether patient email verification is enabled.
     */
    public boolean getPatientEmailVerificationEnabled(Long facilityId) {
        return configService.getBooleanValue(facilityId, IdentityAccessKeys.KEY_PATIENT_EMAIL_VERIFICATION_ENABLED).orElse(true);
    }

    /**
     * Whether patient email verification is mandatory.
     */
    public boolean getPatientEmailVerificationRequired(Long facilityId) {
        return configService.getBooleanValue(facilityId, IdentityAccessKeys.KEY_PATIENT_EMAIL_VERIFICATION_REQUIRED).orElse(true);
    }

    /**
     * Whether patient phone verification is enabled.
     */
    public boolean getPatientPhoneVerificationEnabled(Long facilityId) {
        return configService.getBooleanValue(facilityId, IdentityAccessKeys.KEY_PATIENT_PHONE_VERIFICATION_ENABLED).orElse(true);
    }

    /**
     * Whether patient phone verification is mandatory.
     */
    public boolean getPatientPhoneVerificationRequired(Long facilityId) {
        return configService.getBooleanValue(facilityId, IdentityAccessKeys.KEY_PATIENT_PHONE_VERIFICATION_REQUIRED).orElse(true);
    }

    /**
     * Allowed OTP delivery channels for patient phone verification.
     */
    public List<PhoneOtpChannel> getPatientPhoneVerificationOtpChannels(Long facilityId) {
        return configService.getList(facilityId, IdentityAccessKeys.KEY_PATIENT_PHONE_VERIFICATION_OTP_CHANNELS)
                .map(list -> list.stream().map(Object::toString).map(PhoneOtpChannel::valueOf).collect(Collectors.toList()))
                .orElse(List.of(PhoneOtpChannel.SMS, PhoneOtpChannel.WHATSAPP));
    }
    //#endregion

    //#region Staff Doctor Profile

    /**
     * Whether doctor profile setup is enabled for staff.
     */
    public boolean getStaffDoctorProfileSetupEnabled(Long facilityId) {
        return configService.getBooleanValue(facilityId, IdentityAccessKeys.KEY_STAFF_DOCTOR_PROFILE_SETUP_ENABLED).orElse(true);
    }

    /**
     * Whether doctor profile setup is mandatory for staff.
     */
    public boolean getStaffDoctorProfileSetupRequired(Long facilityId) {
        return configService.getBooleanValue(facilityId, IdentityAccessKeys.KEY_STAFF_DOCTOR_PROFILE_SETUP_REQUIRED).orElse(true);
    }
    //#endregion

    //#region Account Setup

    /**
     * Expiry duration for account setup tokens in minutes.
     */
    public int getAccountSetupTokenExpiryMinutes(Long facilityId) {
        return configService.getIntegerValue(facilityId, IdentityAccessKeys.KEY_ACCOUNT_SETUP_TOKEN_EXPIRY_MINUTES).orElse(1440);
    }

    /**
     * Notification channels for staff setup.
     */
    public List<Channels> getStaffAccountSetupDeliveryChannels(Long facilityId) {
        return configService.getList(facilityId, IdentityAccessKeys.KEY_ACCOUNT_SETUP_STAFF_DELIVERY_CHANNELS)
                .map(this::mapToChannels).orElse(List.of(Channels.EMAIL));
    }

    /**
     * Notification channels for patient setup.
     */
    public List<Channels> getPatientAccountSetupDeliveryChannels(Long facilityId) {
        return configService.getList(facilityId, IdentityAccessKeys.KEY_ACCOUNT_SETUP_PATIENT_DELIVERY_CHANNELS)
                .map(this::mapToChannels).orElse(List.of(Channels.EMAIL));
    }
    //#endregion

    //#region Verification Templates

    /**
     * Email template for OTP verification.
     */
    public String getEmailVerificationTemplate(Long facilityId) {
        return configService.getStringValue(facilityId, IdentityAccessKeys.KEY_EMAIL_VERIFICATION_TEMPLATE).orElse("verification-otp");
    }

    /**
     * SMS template for phone verification.
     */
    public String getSmsVerificationTemplate(Long facilityId) {
        return configService.getStringValue(facilityId, IdentityAccessKeys.KEY_SMS_VERIFICATION_TEMPLATE).orElse("verification-otp");
    }

    /**
     * WhatsApp template for phone verification.
     */
    public String getWhatsappVerificationTemplate(Long facilityId) {
        return configService.getStringValue(facilityId, IdentityAccessKeys.KEY_WHATSAPP_VERIFICATION_TEMPLATE).orElse("verification-otp");
    }
    //#endregion

    //#region Account Setup Templates

    /**
     * Email template for account setup.
     */
    public String getAccountSetupEmailTemplate(Long facilityId) {
        return configService.getStringValue(facilityId, IdentityAccessKeys.KEY_ACCOUNT_SETUP_EMAIL_TEMPLATE).orElse("account-setup");
    }

    /**
     * SMS template for account setup.
     */
    public String getAccountSetupSmsTemplate(Long facilityId) {
        return configService.getStringValue(facilityId, IdentityAccessKeys.KEY_ACCOUNT_SETUP_SMS_TEMPLATE).orElse("account-setup");
    }

    /**
     * WhatsApp template for account setup.
     */
    public String getAccountSetupWhatsappTemplate(Long facilityId) {
        return configService.getStringValue(facilityId, IdentityAccessKeys.KEY_ACCOUNT_SETUP_WHATSAPP_TEMPLATE).orElse("account-setup");
    }
    //#endregion

    //#region Password Reset Templates

    /**
     * Email template for password reset.
     */
    public String getPasswordResetEmailTemplate(Long facilityId) {
        return configService.getStringValue(facilityId, IdentityAccessKeys.KEY_PASSWORD_RESET_EMAIL_TEMPLATE).orElse("password-reset");
    }

    /**
     * SMS template for password reset.
     */
    public String getPasswordResetSmsTemplate(Long facilityId) {
        return configService.getStringValue(facilityId, IdentityAccessKeys.KEY_PASSWORD_RESET_SMS_TEMPLATE).orElse("password-reset");
    }

    /**
     * WhatsApp template for password reset.
     */
    public String getPasswordResetWhatsappTemplate(Long facilityId) {
        return configService.getStringValue(facilityId, IdentityAccessKeys.KEY_PASSWORD_RESET_WHATSAPP_TEMPLATE).orElse("password-reset");
    }
    //#endregion

    //#region Identity Verification Limits

    /**
     * Window for requesting new identity verification codes (flood protection).
     */
    public int getIdentityVerificationRateLimitWindowMinutes(Long facilityId) {
        return configService.getIntegerValue(facilityId, IdentityAccessKeys.KEY_IDENTITY_VERIFICATION_RATE_LIMIT_WINDOW_MINUTES).orElse(60);
    }

    /**
     * Max number of verification code requests allowed in the identity window.
     */
    public int getIdentityVerificationRateLimitMaxRequests(Long facilityId) {
        return configService.getIntegerValue(facilityId, IdentityAccessKeys.KEY_IDENTITY_VERIFICATION_RATE_LIMIT_MAX_REQUESTS).orElse(5);
    }

    /**
     * Max incorrect OTP inputs allowed for an identity verification code (brute-force protection).
     */
    public int getIdentityVerificationOtpMaxInputAttempts(Long facilityId) {
        return configService.getIntegerValue(facilityId, IdentityAccessKeys.KEY_IDENTITY_VERIFICATION_OTP_MAX_INPUT_ATTEMPTS).orElse(3);
    }

    /**
     * Lifetime of an identity verification OTP.
     */
    public int getIdentityVerificationOtpExpiryMinutes(Long facilityId) {
        return configService.getIntegerValue(facilityId, IdentityAccessKeys.KEY_IDENTITY_VERIFICATION_OTP_EXPIRY_MINUTES).orElse(10);
    }
    //#endregion

    //#region Password Reset Configuration & Limits

    /**
     * Notification channels for password reset.
     */
    public List<Channels> getPasswordResetDeliveryChannels(Long facilityId) {
        return configService.getList(facilityId, IdentityAccessKeys.KEY_PASSWORD_RESET_DELIVERY_CHANNELS)
                .map(this::mapToChannels).orElse(List.of(Channels.EMAIL));
    }

    /**
     * Window for requesting new password reset OTPs (flood protection).
     */
    public int getPasswordResetRateLimitWindowMinutes(Long facilityId) {
        return configService.getIntegerValue(facilityId, IdentityAccessKeys.KEY_PASSWORD_RESET_RATE_LIMIT_WINDOW_MINUTES).orElse(30);
    }

    /**
     * Max number of password reset requests allowed in the window.
     */
    public int getPasswordResetRateLimitMaxRequests(Long facilityId) {
        return configService.getIntegerValue(facilityId, IdentityAccessKeys.KEY_PASSWORD_RESET_RATE_LIMIT_MAX_REQUESTS).orElse(3);
    }

    /**
     * Max incorrect OTP inputs allowed for a password reset (brute-force protection).
     */
    public int getPasswordResetOtpMaxInputAttempts(Long facilityId) {
        return configService.getIntegerValue(facilityId, IdentityAccessKeys.KEY_PASSWORD_RESET_OTP_MAX_INPUT_ATTEMPTS).orElse(3);
    }

    /**
     * Lifetime of a password reset OTP.
     */
    public int getPasswordResetOtpExpiryMinutes(Long facilityId) {
        return configService.getIntegerValue(facilityId, IdentityAccessKeys.KEY_PASSWORD_RESET_OTP_EXPIRY_MINUTES).orElse(15);
    }

    /**
     * Builds a RateLimitConfig for password reset intent.
     */
    public sentia.aryamba.clinic_mgmt.modules.verification.models.RateLimitConfig getPasswordResetRateLimitConfig(Long facilityId) {
        var config = new sentia.aryamba.clinic_mgmt.modules.verification.models.RateLimitConfig();
        config.setWindowMinutes(getPasswordResetRateLimitWindowMinutes(facilityId));
        config.setMaxRequests(getPasswordResetRateLimitMaxRequests(facilityId));
        config.setOtpExpiryMinutes(getPasswordResetOtpExpiryMinutes(facilityId));
        config.setMaxInputAttempts(getPasswordResetOtpMaxInputAttempts(facilityId));
        return config;
    }

    /**
     * Checks if a specific channel is enabled for password reset.
     */
    public boolean isPasswordResetChannelEnabled(Long facilityId, Channels channel) {
        return getPasswordResetDeliveryChannels(facilityId).contains(channel);
    }
    //#endregion

    //#region Private Mapping Helpers
    private List<Channels> mapToChannels(List<?> list) {
        return list.stream()
                .map(Object::toString)
                .map(Channels::fromValue)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }
    //#endregion
}