package sentia.aryamba.clinic_mgmt.modules.session.services;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import sentia.aryamba.clinic_mgmt.modules.configmgmt.services.ConfigService;
import sentia.aryamba.clinic_mgmt.modules.messaging.core.models.Channels;
import sentia.aryamba.clinic_mgmt.modules.session.constants.AuthCommonConst;

/**
 * Service for managing authentication and onboarding related configurations at facility level.
 */
@Service
@RequiredArgsConstructor
public class AuthConfigHelper {

    private final ConfigService configService;

    //#region Onboarding Verification Configuration

    /**
     * Whether phone verification is enabled during onboarding.
     * Default: true
     */
    public boolean getPhoneVerificationEnabled(Long facilityId) {
        return configService.getBooleanValue(facilityId, AuthCommonConst.KEY_ONBOARDING_PHONE_VERIFICATION_ENABLED).orElse(true);
    }

    /**
     * Whether phone verification is mandatory during onboarding.
     * Default: true
     */
    public boolean getPhoneVerificationRequired(Long facilityId) {
        return configService.getBooleanValue(facilityId, AuthCommonConst.KEY_ONBOARDING_PHONE_VERIFICATION_REQUIRED).orElse(true);
    }

    /**
     * Whether email verification is enabled during onboarding.
     * Default: true
     */
    public boolean getEmailVerificationEnabled(Long facilityId) {
        return configService.getBooleanValue(facilityId, AuthCommonConst.KEY_ONBOARDING_EMAIL_VERIFICATION_ENABLED).orElse(true);
    }

    /**
     * Whether email verification is mandatory during onboarding.
     * Default: true
     */
    public boolean getEmailVerificationRequired(Long facilityId) {
        return configService.getBooleanValue(facilityId, AuthCommonConst.KEY_ONBOARDING_EMAIL_VERIFICATION_REQUIRED).orElse(true);
    }

    //#endregion

    //#region Token Configuration

    /**
     * Gets the expiry duration for onboarding tokens in minutes.
     * Default: 24 hours (1440 minutes)
     */
    public int getOnboardingTokenExpiryMinutes(Long facilityId) {
        return configService.getIntegerValue(facilityId, AuthCommonConst.KEY_ONBOARDING_TOKEN_EXPIRY_MINUTES).orElse(1440);
    }

    //#endregion

    /**
     * Gets onboarding delivery channels specifically for staff.
     * Falls back to general onboarding channels if not set.
     */
    public List<Channels> getStaffOnboardingDeliveryChannels(Long facilityId) {
        return configService.getList(facilityId, AuthCommonConst.KEY_STAFF_ONBOARDING_DELIVERY_CHANNELS)
                .map(this::mapToChannels)
                .orElse(List.of(Channels.EMAIL));
    }

    /**
     * Gets onboarding delivery channels specifically for patients.
     * Falls back to email if not set.
     */
    public List<Channels> getPatientOnboardingDeliveryChannels(Long facilityId) {
        return configService.getList(facilityId, AuthCommonConst.KEY_PATIENT_ONBOARDING_DELIVERY_CHANNELS)
                .map(this::mapToChannels)
                .orElse(List.of(Channels.EMAIL));
    }

    private List<Channels> mapToChannels(List<?> list) {
        return list.stream()
                .map(Object::toString)
                .map(Channels::fromValue)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    //#region Email Template Configuration

    /**
     * Gets the custom email template name for staff onboarding.
     * Returns empty if using default template.
     */
    public String getStaffOnboardingEmailTemplate(Long facilityId) {
        return configService.getStringValue(facilityId, AuthCommonConst.KEY_EMAIL_TEMPLATE_STAFF_ONBOARDING).orElse(null);
    }

    /**
     * Gets the custom email template name for patient onboarding.
     * Returns empty if using default template.
     */
    public String getPatientOnboardingEmailTemplate(Long facilityId) {
        return configService.getStringValue(facilityId, AuthCommonConst.KEY_EMAIL_TEMPLATE_PATIENT_ONBOARDING).orElse(null);
    }

    //#endregion

    //#region Password Reset Configuration

    /**
     * Whether email support is enabled for password reset.
     * Default: true
     */
    public boolean getPasswordResetSupportEmail(Long facilityId) {
        return configService.getBooleanValue(facilityId, AuthCommonConst.KEY_PASSWORD_RESET_SUPPORT_EMAIL).orElse(true);
    }

    /**
     * Whether SMS support is enabled for password reset.
     * Default: true
     */
    public boolean getPasswordResetSupportSms(Long facilityId) {
        return configService.getBooleanValue(facilityId, AuthCommonConst.KEY_PASSWORD_RESET_SUPPORT_SMS).orElse(true);
    }

    /**
     * Whether WhatsApp support is enabled for password reset.
     * Default: true
     */
    public boolean getPasswordResetSupportWhatsapp(Long facilityId) {
        return configService.getBooleanValue(facilityId, AuthCommonConst.KEY_PASSWORD_RESET_SUPPORT_WHATSAPP).orElse(true);
    }

    //#endregion

    //#region Verification Rate Limits

    /**
     * Gets the window in minutes for verification rate limiting.
     * Default: 60 minutes
     */
    public int getVerificationRateLimitWindowMinutes(Long facilityId) {
        return configService.getIntegerValue(facilityId, AuthCommonConst.KEY_VERIFICATION_RATE_LIMIT_WINDOW_MINUTES).orElse(60);
    }

    /**
     * Gets the maximum number of attempts allowed for verification within the window.
     * Default: 5 attempts
     */
    public int getVerificationMaxAttempts(Long facilityId) {
        return configService.getIntegerValue(facilityId, AuthCommonConst.KEY_VERIFICATION_MAX_ATTEMPTS).orElse(5);
    }

    /**
     * Gets the expiry time in minutes for verification codes.
     * Default: 10 minutes
     */
    public int getVerificationExpiryMinutes(Long facilityId) {
        return configService.getIntegerValue(facilityId, AuthCommonConst.KEY_VERIFICATION_EXPIRY_MINUTES).orElse(10);
    }

    /**
     * Gets the OTP length for verification.
     * Constrained between 4 and 6. Default: 6.
     */
    public int getVerificationOtpLength(Long facilityId) {
        int length = configService.getIntegerValue(facilityId, AuthCommonConst.KEY_VERIFICATION_OTP_LENGTH).orElse(6);
        if (length < 4) return 4;
        if (length > 6) return 6;
        return length;
    }

    //#endregion

    //#region Profile Picture Configuration

    /**
     * Whether profile picture upload is enabled for staff during onboarding.
     * Default: true
     */
    public boolean getStaffProfilePictureEnabled(Long facilityId) {
        return configService.getBooleanValue(facilityId, AuthCommonConst.KEY_STAFF_PROFILE_PICTURE_ENABLED).orElse(true);
    }

    /**
     * Whether profile picture upload is required for staff during onboarding.
     * Default: false
     */
    public boolean getStaffProfilePictureRequired(Long facilityId) {
        return configService.getBooleanValue(facilityId, AuthCommonConst.KEY_STAFF_PROFILE_PICTURE_REQUIRED).orElse(false);
    }

    /**
     * Whether profile picture upload is enabled for patients during onboarding.
     * Default: true
     */
    public boolean getPatientProfilePictureEnabled(Long facilityId) {
        return configService.getBooleanValue(facilityId, AuthCommonConst.KEY_PATIENT_PROFILE_PICTURE_ENABLED).orElse(true);
    }

    /**
     * Whether profile picture upload is required for patients during onboarding.
     * Default: false
     */
    public boolean getPatientProfilePictureRequired(Long facilityId) {
        return configService.getBooleanValue(facilityId, AuthCommonConst.KEY_PATIENT_PROFILE_PICTURE_REQUIRED).orElse(false);
    }

    //#endregion

    //#region Doctor Profile Configuration

    /**
     * Whether doctor profile completion is enabled during onboarding.
     * Default: true
     */
    public boolean getDoctorProfileEnabled(Long facilityId) {
        return configService.getBooleanValue(facilityId, AuthCommonConst.KEY_DOCTOR_PROFILE_ENABLED).orElse(true);
    }

    /**
     * Whether doctor profile completion is required during onboarding.
     * Default: true
     */
    public boolean getDoctorProfileRequired(Long facilityId) {
        return configService.getBooleanValue(facilityId, AuthCommonConst.KEY_DOCTOR_PROFILE_REQUIRED).orElse(true);
    }

    //#endregion
}
