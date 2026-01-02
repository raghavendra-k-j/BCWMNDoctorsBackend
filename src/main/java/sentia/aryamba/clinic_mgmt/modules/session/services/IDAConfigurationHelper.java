package sentia.aryamba.clinic_mgmt.modules.session.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.commons.models.OtpResendPolicy;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PhoneOtpChannel;
import sentia.aryamba.clinic_mgmt.modules.commons.models.RateLimitConfig;
import sentia.aryamba.clinic_mgmt.modules.configmgmt.services.ConfigService;
import sentia.aryamba.clinic_mgmt.modules.messaging.core.models.Channels;
import sentia.aryamba.clinic_mgmt.modules.session.constants.IDAKeys;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Service for managing Identity (Onboarding/Setup) and Access (Auth/Recovery) configurations.
 */
@Service
@RequiredArgsConstructor
public class IDAConfigurationHelper {

    private final ConfigService configService;

    //#region Otp Expiry Minutes
    public int getEmailVerificationSessionExpiryMinutes(Long facilityId) {
        return configService.getIntegerValue(facilityId, IDAKeys.EMAIL_VERIFICATION_SESSION_EXPIRY_MINUTES).orElse(20);
    }

    public int getEmailOtpExpiryMinutes(Long facilityId) {
        return configService.getIntegerValue(facilityId, IDAKeys.EMAIL_OTP_EXPIRY_MINUTES).orElse(10);
    }

    public int getPhoneOtpExpiryMinutes(Long facilityId) {
        return configService.getIntegerValue(facilityId, IDAKeys.PHONE_OTP_EXPIRY_MINUTES).orElse(10);
    }
    //#endregion


    //#region Otp Resent Policy
    private OtpResendPolicy getOtpResendPolicy(Long facilityId, String configKey) {
        var map = configService.getMap(facilityId, configKey).orElse(null);
        if (map == null) {
            return new OtpResendPolicy(60, 3, 2.0, 300);
        }
        int initialDelaySeconds = (int) map.getOrDefault("initialDelaySeconds", 60);
        int backOffThreshold = (int) map.getOrDefault("backOffThreshold", 3);
        double multiplier = Double.parseDouble(map.getOrDefault("multiplier", 2.0).toString());
        int maxDelaySeconds = (int) map.getOrDefault("maxDelaySeconds", 300);
        return new OtpResendPolicy(initialDelaySeconds, backOffThreshold, multiplier, maxDelaySeconds);
    }

    public OtpResendPolicy getEmailOtpResentPolicy(Long facilityId) {
        return getOtpResendPolicy(facilityId, IDAKeys.EMAIL_OTP_RESEND_POLICY);
    }

    public OtpResendPolicy getPhoneOtpResentPolicy(Long facilityId) {
        return getOtpResendPolicy(facilityId, IDAKeys.PHONE_OTP_RESEND_POLICY);
    }
    //#endregion


    //#region First Time Password

    /**
     * Expiry duration for first-time passwords in minutes.
     * Defaults to 1440 minutes (24 hours) if not set.
     */
    public int getFirstTimePasswordExpiryMinutes(Long facilityId) {
        return configService.getIntegerValue(facilityId, IDAKeys.KEY_FIRST_TIME_PASSWORD_EXPIRY_MINUTES).orElse(1440);
    }
    //#endregion

    public int getPhoneVerificationOtpResentIntervalSeconds(Long facilityId) {
        return configService.getIntegerValue(facilityId, IDAKeys.KEY_PHONE_VERIFICATION_OTP_RESENT_INTERVAL_SECONDS).orElse(60);
    }

    public int getEmailVerificationOtpResentIntervalSeconds(Long facilityId) {
        return configService.getIntegerValue(facilityId, IDAKeys.KEY_PHONE_VERIFICATION_OTP_RESENT_INTERVAL_SECONDS).orElse(60);
    }

    //#region Staff Verification

    /**
     * Whether staff email verification is enabled.
     */
    public boolean getStaffEmailVerificationEnabled(Long facilityId) {
        return configService.getBooleanValue(facilityId, IDAKeys.KEY_STAFF_EMAIL_VERIFICATION_ENABLED).orElse(false);
    }

    /**
     * Whether staff email verification is mandatory.
     */
    public boolean getStaffEmailVerificationRequired(Long facilityId) {
        return configService.getBooleanValue(facilityId, IDAKeys.KEY_STAFF_EMAIL_VERIFICATION_REQUIRED).orElse(true);
    }

    /**
     * Whether staff phone verification is enabled.
     */
    public boolean getStaffPhoneVerificationEnabled(Long facilityId) {
        return configService.getBooleanValue(facilityId, IDAKeys.KEY_STAFF_PHONE_VERIFICATION_ENABLED).orElse(true);
    }

    /**
     * Whether staff phone verification is mandatory.
     */
    public boolean getStaffPhoneVerificationRequired(Long facilityId) {
        return configService.getBooleanValue(facilityId, IDAKeys.KEY_STAFF_PHONE_VERIFICATION_REQUIRED).orElse(true);
    }

    /**
     * Default OTP delivery channel for staff phone verification.
     * If null, User selected channel or is used.
     */
    public PhoneOtpChannel getStaffPhoneVerificationDefaultOtpChannel(Long facilityId) {
        return configService.getStringValue(facilityId, IDAKeys.KEY_STAFF_PHONE_VERIFICATION_DEFAULT_OTP_CHANNEL).map(PhoneOtpChannel::valueOf).orElse(null);
    }


    /**
     * Allowed OTP delivery channels for staff phone verification.
     */
    public List<PhoneOtpChannel> getStaffPhoneVerificationOtpChannels(Long facilityId) {
        return configService.getList(facilityId, IDAKeys.KEY_STAFF_PHONE_VERIFICATION_OTP_CHANNELS).map(list -> list.stream().map(Object::toString).map(PhoneOtpChannel::valueOf).collect(Collectors.toList())).orElse(List.of(PhoneOtpChannel.SMS, PhoneOtpChannel.WHATSAPP));
    }
    //#endregion

    //#region Patient Verification

    /**
     * Whether patient email verification is enabled.
     */
    public boolean getPatientEmailVerificationEnabled(Long facilityId) {
        return configService.getBooleanValue(facilityId, IDAKeys.KEY_PATIENT_EMAIL_VERIFICATION_ENABLED).orElse(true);
    }

    /**
     * Whether patient email verification is mandatory.
     */
    public boolean getPatientEmailVerificationRequired(Long facilityId) {
        return configService.getBooleanValue(facilityId, IDAKeys.KEY_PATIENT_EMAIL_VERIFICATION_REQUIRED).orElse(true);
    }

    /**
     * Whether patient phone verification is enabled.
     */
    public boolean getPatientPhoneVerificationEnabled(Long facilityId) {
        return configService.getBooleanValue(facilityId, IDAKeys.KEY_PATIENT_PHONE_VERIFICATION_ENABLED).orElse(true);
    }

    /**
     * Whether patient phone verification is mandatory.
     */
    public boolean getPatientPhoneVerificationRequired(Long facilityId) {
        return configService.getBooleanValue(facilityId, IDAKeys.KEY_PATIENT_PHONE_VERIFICATION_REQUIRED).orElse(true);
    }

    /**
     * Allowed OTP delivery channels for patient phone verification.
     */
    public List<PhoneOtpChannel> getPatientPhoneVerificationOtpChannels(Long facilityId) {
        return configService.getList(facilityId, IDAKeys.KEY_PATIENT_PHONE_VERIFICATION_OTP_CHANNELS).map(list -> list.stream().map(Object::toString).map(PhoneOtpChannel::valueOf).collect(Collectors.toList())).orElse(List.of(PhoneOtpChannel.SMS, PhoneOtpChannel.WHATSAPP));
    }

    /**
     * Default OTP delivery channel for patient phone verification.
     * If null, User selected channel is used.
     */
    public PhoneOtpChannel getPatientPhoneVerificationDefaultOtpChannel(Long facilityId) {
        return configService.getStringValue(facilityId, IDAKeys.KEY_PATIENT_PHONE_VERIFICATION_DEFAULT_OTP_CHANNEL).map(PhoneOtpChannel::valueOf).orElse(null);
    }


    //#endregion

    //#region Staff Doctor Profile

    /**
     * Whether doctor profile setup is enabled for staff.
     */
    public boolean getDoctorProfileSetupEnabled(Long facilityId) {
        return configService.getBooleanValue(facilityId, IDAKeys.DOCTOR_PROFILE_SETUP_ENABLED).orElse(true);
    }

    /**
     * Whether doctor profile setup is mandatory for staff.
     */
    public boolean getStaffDoctorProfileSetupRequired(Long facilityId) {
        return configService.getBooleanValue(facilityId, IDAKeys.DOCTOR_PROFILE_SETUP_REQUIRED).orElse(false);
    }

    public boolean getStaffDoctorProfileRegistrationCertificateRequired(Long facilityId) {
        return configService.getBooleanValue(facilityId, IDAKeys.KEY_STAFF_DOCTOR_PROFILE_REGISTRATION_CERTIFICATE_REQUIRED).orElse(true);
    }

    public boolean getStaffDoctorProfileDigitalSignatureRequired(Long facilityId) {
        return configService.getBooleanValue(facilityId, IDAKeys.KEY_STAFF_DOCTOR_PROFILE_DIGITAL_SIGNATURE_REQUIRED).orElse(true);
    }
    //#endregion

    //#region Account Setup

    /**
     * Expiry duration for account setup tokens in minutes.
     */
    public int getAccountSetupTokenExpiryMinutes(Long facilityId) {
        return configService.getIntegerValue(facilityId, IDAKeys.KEY_ACCOUNT_SETUP_TOKEN_EXPIRY_MINUTES).orElse(1440);
    }

    /**
     * Notification channels for staff setup.
     */
    public List<Channels> getStaffAccountSetupDefaultChannels(Long facilityId) {
        return configService.getList(facilityId, IDAKeys.KEY_ACCOUNT_SETUP_STAFF_DEFAULT_CHANNELS).map(this::mapToChannels).orElse(List.of(Channels.EMAIL));
    }

    /**
     * Notification channels supported for staff account setup.
     */
    public List<Channels> getStaffAccountSetupSupportedChannels(Long facilityId) {
        return configService.getList(facilityId, IDAKeys.KEY_ACCOUNT_SETUP_STAFF_SUPPORTED_CHANNELS).map(this::mapToChannels).orElse(List.of(Channels.EMAIL, Channels.SMS, Channels.WHATSAPP));
    }

    /**
     * Notification channels for patient setup.
     */
    public List<Channels> getPatientAccountSetupDefaultChannels(Long facilityId) {
        return configService.getList(facilityId, IDAKeys.KEY_ACCOUNT_SETUP_PATIENT_DEFAULT_CHANNELS).map(this::mapToChannels).orElse(List.of(Channels.EMAIL));
    }

    /**
     * Notification channels supported for patient account setup.
     */
    public List<Channels> getPatientAccountSetupSupportedChannels(Long facilityId) {
        return configService.getList(facilityId, IDAKeys.KEY_ACCOUNT_SETUP_PATIENT_SUPPORTED_CHANNELS).map(this::mapToChannels).orElse(List.of(Channels.EMAIL, Channels.SMS, Channels.WHATSAPP));
    }

    //#endregion

    //#region Verification Templates

    /**
     * Email template for OTP verification.
     */
    public String getEmailVerificationTemplate(Long facilityId) {
        return configService.getStringValue(facilityId, IDAKeys.KEY_EMAIL_VERIFICATION_TEMPLATE).orElse("verification-otp");
    }

    /**
     * SMS template for phone verification.
     */
    public String getSmsVerificationTemplate(Long facilityId) {
        return configService.getStringValue(facilityId, IDAKeys.KEY_SMS_VERIFICATION_TEMPLATE).orElse("verification-otp");
    }

    /**
     * WhatsApp template for phone verification.
     */
    public String getWhatsappVerificationTemplate(Long facilityId) {
        return configService.getStringValue(facilityId, IDAKeys.KEY_WHATSAPP_VERIFICATION_TEMPLATE).orElse("verification-otp");
    }
    //#endregion

    /**
     * Email template for password reset.
     */
    public String getPasswordResetEmailTemplate(Long facilityId) {
        return configService.getStringValue(facilityId, IDAKeys.KEY_PASSWORD_RESET_EMAIL_TEMPLATE).orElse("password-reset");
    }

    /**
     * SMS template for password reset.
     */
    public String getPasswordResetSmsTemplate(Long facilityId) {
        return configService.getStringValue(facilityId, IDAKeys.KEY_PASSWORD_RESET_SMS_TEMPLATE).orElse("password-reset");
    }

    /**
     * WhatsApp template for password reset.
     */
    public String getPasswordResetWhatsappTemplate(Long facilityId) {
        return configService.getStringValue(facilityId, IDAKeys.KEY_PASSWORD_RESET_WHATSAPP_TEMPLATE).orElse("password-reset");
    }
    //#endregion

    //#region Identity Verification Limits

    /**
     * Window for requesting new identity verification codes (flood protection).
     */
    public int getIdentityVerificationRateLimitWindowMinutes(Long facilityId) {
        return configService.getIntegerValue(facilityId, IDAKeys.KEY_IDENTITY_VERIFICATION_RATE_LIMIT_WINDOW_MINUTES).orElse(60);
    }

    /**
     * Max number of verification code requests allowed in the identity window.
     */
    public int getIdentityVerificationRateLimitMaxRequests(Long facilityId) {
        return configService.getIntegerValue(facilityId, IDAKeys.KEY_IDENTITY_VERIFICATION_RATE_LIMIT_MAX_REQUESTS).orElse(5);
    }

    /**
     * Max incorrect OTP inputs allowed for an identity verification code (brute-force protection).
     */
    public int getIdentityVerificationOtpMaxInputAttempts(Long facilityId) {
        return configService.getIntegerValue(facilityId, IDAKeys.KEY_IDENTITY_VERIFICATION_OTP_MAX_INPUT_ATTEMPTS).orElse(3);
    }

    /**
     * Lifetime of an identity verification OTP.
     */
    public int getIdentityVerificationOtpExpiryMinutes(Long facilityId) {
        return configService.getIntegerValue(facilityId, IDAKeys.KEY_IDENTITY_VERIFICATION_OTP_EXPIRY_MINUTES).orElse(10);
    }

    /**
     * Builds a RateLimitConfig for identity verification intent.
     */
    public RateLimitConfig getVerificationRateLimitConfig(Long facilityId) {
        var config = new RateLimitConfig();
        config.setWindowMinutes(getIdentityVerificationRateLimitWindowMinutes(facilityId));
        config.setMaxRequests(getIdentityVerificationRateLimitMaxRequests(facilityId));
        config.setOtpExpiryMinutes(getIdentityVerificationOtpExpiryMinutes(facilityId));
        config.setMaxInputAttempts(getIdentityVerificationOtpMaxInputAttempts(facilityId));
        return config;
    }

    /**
     * Checks if a specific channel is enabled for identity verification.
     */
    public boolean isVerificationChannelEnabled(Long facilityId, Channels channel) {
        // Email is always enabled if email verification is enabled
        if (Channels.EMAIL.equals(channel)) {
            return getStaffEmailVerificationEnabled(facilityId) || getPatientEmailVerificationEnabled(facilityId);
        }
        // For SMS/WhatsApp, check phone verification is enabled
        if (getStaffPhoneVerificationEnabled(facilityId)) {
            List<PhoneOtpChannel> staffChannels = getStaffPhoneVerificationOtpChannels(facilityId);
            if (Channels.SMS.equals(channel) && staffChannels.contains(PhoneOtpChannel.SMS)) return true;
            if (Channels.WHATSAPP.equals(channel) && staffChannels.contains(PhoneOtpChannel.WHATSAPP)) return true;
        }
        if (getPatientPhoneVerificationEnabled(facilityId)) {
            List<PhoneOtpChannel> patientChannels = getPatientPhoneVerificationOtpChannels(facilityId);
            if (Channels.SMS.equals(channel) && patientChannels.contains(PhoneOtpChannel.SMS)) return true;
            if (Channels.WHATSAPP.equals(channel) && patientChannels.contains(PhoneOtpChannel.WHATSAPP)) return true;
        }
        return false;
    }
    //#endregion

    //#region Password Reset Configuration & Limits

    /**
     * Notification channels for password reset.
     */
    public List<Channels> getPasswordResetDeliveryChannels(Long facilityId) {
        return configService.getList(facilityId, IDAKeys.KEY_PASSWORD_RESET_DELIVERY_CHANNELS).map(this::mapToChannels).orElse(List.of(Channels.EMAIL));
    }

    /**
     * Window for requesting new password reset OTPs (flood protection).
     */
    public int getPasswordResetRateLimitWindowMinutes(Long facilityId) {
        return configService.getIntegerValue(facilityId, IDAKeys.KEY_PASSWORD_RESET_RATE_LIMIT_WINDOW_MINUTES).orElse(30);
    }

    /**
     * Max number of password reset requests allowed in the window.
     */
    public int getPasswordResetRateLimitMaxRequests(Long facilityId) {
        return configService.getIntegerValue(facilityId, IDAKeys.KEY_PASSWORD_RESET_RATE_LIMIT_MAX_REQUESTS).orElse(3);
    }

    /**
     * Max incorrect OTP inputs allowed for a password reset (brute-force protection).
     */
    public int getPasswordResetOtpMaxInputAttempts(Long facilityId) {
        return configService.getIntegerValue(facilityId, IDAKeys.KEY_PASSWORD_RESET_OTP_MAX_INPUT_ATTEMPTS).orElse(3);
    }

    /**
     * Lifetime of a password reset OTP.
     */
    public int getPasswordResetOtpExpiryMinutes(Long facilityId) {
        return configService.getIntegerValue(facilityId, IDAKeys.KEY_PASSWORD_RESET_OTP_EXPIRY_MINUTES).orElse(15);
    }

    /**
     * Builds a RateLimitConfig for password reset intent.
     */
    public RateLimitConfig getPasswordResetRateLimitConfig(Long facilityId) {
        var config = new RateLimitConfig();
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
        return list.stream().map(Object::toString).map(Channels::fromValue).filter(Objects::nonNull).collect(Collectors.toList());
    }

    public Integer getOtpLength(Long facilityId) {
        return 6;
    }
    //#endregion
}