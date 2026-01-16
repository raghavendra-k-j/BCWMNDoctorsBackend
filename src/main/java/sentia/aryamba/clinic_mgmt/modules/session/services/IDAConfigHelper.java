package sentia.aryamba.clinic_mgmt.modules.session.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.commons.models.AspectRatio;
import sentia.aryamba.clinic_mgmt.modules.commons.models.ConsentDocument;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PhoneOtpChannel;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AppLinkService;
import sentia.aryamba.clinic_mgmt.modules.configmgmt.services.ConfigService;
import sentia.aryamba.clinic_mgmt.modules.session.constants.IDAKeys;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;
import sentia.aryamba.clinic_mgmt.modules.verification.models.VerificationBackoffPolicy;
import sentia.aryamba.clinic_mgmt.modules.verification.models.VerificationRateLimitPolicy;

import java.util.List;
import java.util.Map;
import java.util.Optional;


/**
 * Service for managing Identity (Onboarding/Setup) and Access (Auth/Recovery) configurations.
 */
@Service
@RequiredArgsConstructor
public class IDAConfigHelper {

    private final ConfigService configService;
    private final AppLinkService appLinkService;


    //#region OTP Length Configurations
    public int getEmailOtpLength(Long facilityId) {
        return configService.getIntegerValue(facilityId, IDAKeys.EMAIL_OTP_LENGTH, 6);
    }

    public int getPhoneOtpLength(Long facilityId) {
        return configService.getIntegerValue(facilityId, IDAKeys.PHONE_OTP_LENGTH, 6);
    }
    //#endregion


    //#region Staff Email Verification Configurations
    public boolean isStaffEmailVerificationEnabled(Long facilityId) {
        return configService.getBooleanValue(facilityId, IDAKeys.STAFF_EMAIL_VERIFICATION_ENABLED, true);
    }

    public boolean isStaffEmailVerificationRequired(Long facilityId) {
        return configService.getBooleanValue(facilityId, IDAKeys.STAFF_EMAIL_VERIFICATION_REQUIRED, false);
    }
    //#endregion


    //#region Patient Email Verification Configurations
    public boolean isPatientEmailVerificationEnabled(Long facilityId) {
        return configService.getBooleanValue(facilityId, IDAKeys.PATIENT_EMAIL_VERIFICATION_ENABLED, true);
    }

    public boolean isPatientEmailVerificationRequired(Long facilityId) {
        return configService.getBooleanValue(facilityId, IDAKeys.PATIENT_EMAIL_VERIFICATION_REQUIRED, false);
    }
    //#endregion


    //#region Staff Phone Verification Configurations
    public boolean isStaffPhoneVerificationEnabled(Long facilityId) {
        return configService.getBooleanValue(facilityId, IDAKeys.STAFF_PHONE_VERIFICATION_ENABLED, false);
    }

    public boolean isStaffPhoneVerificationRequired(Long facilityId) {
        return configService.getBooleanValue(facilityId, IDAKeys.STAFF_PHONE_VERIFICATION_REQUIRED, false);
    }

    public PhoneOtpChannel getStaffPhoneVerificationDefaultOtpChannel(Long facilityId) {
        return getPhoneOtpChannel(facilityId, IDAKeys.STAFF_PHONE_VERIFICATION_DEFAULT_OTP_CHANNEL);
    }

    public List<PhoneOtpChannel> getStaffPhoneVerificationOtpChannels(Long facilityId) {
        return getPhoneOtpChannels(facilityId, IDAKeys.STAFF_PHONE_VERIFICATION_OTP_CHANNELS);
    }
    //#endregion


    //#region Patient Phone Verification Configurations
    public boolean isPatientPhoneVerificationEnabled(Long facilityId) {
        return configService.getBooleanValue(facilityId, IDAKeys.PATIENT_PHONE_VERIFICATION_ENABLED, true);
    }

    public boolean isPatientPhoneVerificationRequired(Long facilityId) {
        return configService.getBooleanValue(facilityId, IDAKeys.PATIENT_PHONE_VERIFICATION_REQUIRED, false);
    }

    public PhoneOtpChannel getPatientPhoneVerificationDefaultOtpChannel(Long facilityId) {
        return getPhoneOtpChannel(facilityId, IDAKeys.PATIENT_PHONE_VERIFICATION_DEFAULT_OTP_CHANNEL);
    }

    public List<PhoneOtpChannel> getPatientPhoneVerificationOtpChannels(Long facilityId) {
        return getPhoneOtpChannels(facilityId, IDAKeys.PATIENT_PHONE_VERIFICATION_OTP_CHANNELS);
    }
    //#endregion


    //#region ConsentDocument Document URL Configurations
    public ConsentDocument getStaffConsentDocument(Long facilityId) {
        return getConsentDocument(facilityId, IDAKeys.STAFF_CONSENT_DOCUMENT, UserType.STAFF);
    }

    public ConsentDocument getPatientConsentDocument(Long facilityId) {
        return getConsentDocument(facilityId, IDAKeys.PATIENT_CONSENT_DOCUMENT, UserType.PATIENT);
    }
    //#endregion


    //#region Profile Picture and Document Configurations
    public long getPatientProfilePictureMaxFileSizeBytes(Long facilityId) {
        return configService.getLongValue(facilityId, IDAKeys.PATIENT_PROFILE_PICTURE_MAX_FILE_SIZE_BYTES, 5242880L); // 5MB default
    }

    public long getStaffProfilePictureMaxFileSizeBytes(Long facilityId) {
        return configService.getLongValue(facilityId, IDAKeys.STAFF_PROFILE_PICTURE_MAX_FILE_SIZE_BYTES, 5242880L); // 5MB default
    }

    public long getDoctorCertificateMaxFileSizeBytes(Long facilityId) {
        return configService.getLongValue(facilityId, IDAKeys.DOCTOR_CERTIFICATE_MAX_FILE_SIZE_BYTES, 10485760L); // 10MB default
    }

    public long getDoctorSignatureMaxFileSizeBytes(Long facilityId) {
        return configService.getLongValue(facilityId, IDAKeys.DOCTOR_SIGNATURE_MAX_FILE_SIZE_BYTES, 2097152L); // 2MB default
    }

    public AspectRatio getDoctorSignatureAspectRatio(Long facilityId) {
        var aspectRatio = getAspectRatio(facilityId, IDAKeys.DOCTOR_SIGNATURE_ASPECT_RATIO);
        return aspectRatio != null ? aspectRatio : new AspectRatio(3.0, 1.0);
    }
    //#endregion


    //#region Doctor Profile Setup Configurations
    public boolean isDoctorProfileSetupEnabled(Long facilityId) {
        return configService.getBooleanValue(facilityId, IDAKeys.DOCTOR_PROFILE_SETUP_ENABLED, true);
    }

    public boolean isDoctorProfileSetupRequired(Long facilityId) {
        return configService.getBooleanValue(facilityId, IDAKeys.DOCTOR_PROFILE_SETUP_REQUIRED, true);
    }

    public boolean isDoctorProfileSetupCertificateRequired(Long facilityId) {
        return configService.getBooleanValue(facilityId, IDAKeys.DOCTOR_PROFILE_SETUP_CERTIFICATE_REQUIRED, true);
    }

    public boolean isDoctorProfileSetupSignatureRequired(Long facilityId) {
        return configService.getBooleanValue(facilityId, IDAKeys.DOCTOR_PROFILE_SETUP_SIGNATURE_REQUIRED, true);
    }
    //#endregion


    //#region Token Configuration

    public int getInitAccountSetupTokenExpiryMinutes(Long facilityId) {
        return configService.getIntegerValue(facilityId, IDAKeys.INIT_ACCOUNT_SETUP_TOKEN_EXPIRY_MINS, 1440); // 24 hours default
    }

    public int getResetPasswordTokenExpiryMinutes(Long facilityId) {
        return configService.getIntegerValue(facilityId, IDAKeys.RESET_PASSWORD_TOKEN_EXPIRY_MINS, 30);
    }

    //#endregion


    //#region Email Verification Configurations
    public int getEmailVerificationSessionExpiryMinutes(Long facilityId) {
        return configService.getIntegerValue(facilityId, IDAKeys.EMAIL_VERIFICATION_SESSION_EXPIRY_MINS, 30);
    }

    public int getEmailVerificationOtpExpiryMinutes(Long facilityId) {
        return configService.getIntegerValue(facilityId, IDAKeys.EMAIL_VERIFICATION_OTP_EXPIRY_MINS, 10);
    }

    public int getEmailVerificationMaxOtpsPerSession(Long facilityId) {
        return configService.getIntegerValue(facilityId, IDAKeys.EMAIL_VERIFICATION_MAX_OTPS_PER_SESSION, 10);
    }

    public int getEmailVerificationMaxVerifyAttemptsPerOtp(Long facilityId) {
        return configService.getIntegerValue(facilityId, IDAKeys.EMAIL_VERIFICATION_MAX_VERIFY_ATTEMPTS_PER_OTP, 3);
    }

    public VerificationRateLimitPolicy getEmailVerificationRateLimitPolicy(Long facilityId) {
        Optional<Map<String, Object>> optionalMap = configService.getMap(facilityId, IDAKeys.EMAIL_VERIFICATION_RATE_LIMIT_POLICY);
        if (optionalMap.isEmpty()) {
            return VerificationRateLimitPolicy.defaults();
        }
        Map<String, Object> map = optionalMap.get();
        int windowMinutes = ConfigService.parseIntOrDefault(map.get("windowMinutes"), 60);
        int maxRequests = ConfigService.parseIntOrDefault(map.get("maxRequests"), 10);
        return new VerificationRateLimitPolicy(windowMinutes, maxRequests);
    }

    public VerificationBackoffPolicy getEmailVerificationBackoffPolicy(Long facilityId) {
        Optional<Map<String, Object>> optionalMap = configService.getMap(facilityId, IDAKeys.EMAIL_VERIFICATION_BACKOFF_POLICY);
        if (optionalMap.isEmpty()) {
            return VerificationBackoffPolicy.defaults();
        }
        Map<String, Object> map = optionalMap.get();
        int fixedAttempts = ConfigService.parseIntOrDefault(map.get("fixedAttempts"), 3);
        int fixedIntervalSeconds = ConfigService.parseIntOrDefault(map.get("fixedIntervalSeconds"), 30);
        int exponentialBaseSeconds = ConfigService.parseIntOrDefault(map.get("exponentialBaseSeconds"), 60);
        int exponentialMaxSeconds = ConfigService.parseIntOrDefault(map.get("exponentialMaxSeconds"), 86400);
        return new VerificationBackoffPolicy(fixedAttempts, fixedIntervalSeconds, exponentialBaseSeconds, exponentialMaxSeconds);
    }
    //#endregion


    //#region Phone Verification Configuration

    public int getPhoneVerificationSessionExpiryMinutes(Long facilityId) {
        return configService.getIntegerValue(facilityId, IDAKeys.PHONE_VERIFICATION_SESSION_EXPIRY_MINS).orElse(20);
    }

    public int getPhoneVerificationOtpExpiryMinutes(Long facilityId) {
        return configService.getIntegerValue(facilityId, IDAKeys.PHONE_VERIFICATION_OTP_EXPIRY_MINS).orElse(10);
    }

    public int getPhoneVerificationMaxOtpsPerSession(Long facilityId) {
        return configService.getIntegerValue(facilityId, IDAKeys.PHONE_VERIFICATION_MAX_OTPS_PER_SESSION).orElse(10);
    }

    public int getPhoneVerificationMaxVerifyAttemptsPerOtp(Long facilityId) {
        return configService.getIntegerValue(facilityId, IDAKeys.PHONE_VERIFICATION_MAX_VERIFY_ATTEMPTS_PER_OTP).orElse(3);
    }

    public VerificationRateLimitPolicy getPhoneVerificationRateLimitPolicy(Long facilityId) {
        Optional<Map<String, Object>> optionalMap = configService.getMap(facilityId, IDAKeys.PHONE_VERIFICATION_RATE_LIMIT_POLICY);
        if (optionalMap.isEmpty()) {
            return VerificationRateLimitPolicy.defaults();
        }
        Map<String, Object> map = optionalMap.get();
        int windowMinutes = ConfigService.parseIntOrDefault(map.get("windowMinutes"), 60);
        int maxRequests = ConfigService.parseIntOrDefault(map.get("maxRequests"), 10);
        return new VerificationRateLimitPolicy(windowMinutes, maxRequests);
    }

    public VerificationBackoffPolicy getPhoneVerificationBackoffPolicy(Long facilityId) {
        Optional<Map<String, Object>> optionalMap = configService.getMap(facilityId, IDAKeys.PHONE_VERIFICATION_BACKOFF_POLICY);
        if (optionalMap.isEmpty()) {
            return VerificationBackoffPolicy.defaults();
        }
        Map<String, Object> map = optionalMap.get();
        int fixedAttempts = ConfigService.parseIntOrDefault(map.get("fixedAttempts"), 3);
        int fixedIntervalSeconds = ConfigService.parseIntOrDefault(map.get("fixedIntervalSeconds"), 30);
        int exponentialBaseSeconds = ConfigService.parseIntOrDefault(map.get("exponentialBaseSeconds"), 60);
        int exponentialMaxSeconds = ConfigService.parseIntOrDefault(map.get("exponentialMaxSeconds"), 86400);
        return new VerificationBackoffPolicy(fixedAttempts, fixedIntervalSeconds, exponentialBaseSeconds, exponentialMaxSeconds);
    }
    //#endregion


    //#region Private Helper Methods

    private PhoneOtpChannel getPhoneOtpChannel(Long facilityId, String configKey) {
        String channelStr = configService.getStringValue(facilityId, configKey, null);
        return channelStr != null ? PhoneOtpChannel.valueOf(channelStr) : PhoneOtpChannel.SMS;
    }

    private List<PhoneOtpChannel> getPhoneOtpChannels(Long facilityId, String configKey) {
        var channelsStr = configService.getList(facilityId, configKey);
        if (channelsStr.isEmpty()) {
            return List.of(PhoneOtpChannel.SMS, PhoneOtpChannel.WHATSAPP);
        }
        return channelsStr.stream().map(channel -> PhoneOtpChannel.requireFromValue(String.valueOf(channel))).toList();
    }

    private ConsentDocument getConsentDocument(Long facilityId, String configKey, UserType userType) {
        Optional<Map<String, Object>> optionalMap = configService.getMap(facilityId, configKey);
        if (optionalMap.isEmpty()) {
            return new ConsentDocument(appLinkService.getConsentDocumentUrl(facilityId, userType), 1);
        }
        Map<String, Object> consentDocumentMap = optionalMap.get();
        String url = (String) consentDocumentMap.get("url");
        Integer version = consentDocumentMap.get("version") != null ? Integer.parseInt(consentDocumentMap.get("version").toString()) : null;
        if (url == null || version == null) {
            return new ConsentDocument(appLinkService.getConsentDocumentUrl(facilityId, userType), 1);
        }
        return new ConsentDocument(url, version);
    }

    private AspectRatio getAspectRatio(Long facilityId, String configKey) {
        Optional<Map<String, Object>> optionalMap = configService.getMap(facilityId, configKey);
        if (optionalMap.isEmpty()) {
            return null;
        }
        Map<String, Object> aspectRatioMap = optionalMap.get();
        Double width = aspectRatioMap.get("width") != null ? Double.parseDouble(aspectRatioMap.get("width").toString()) : null;
        Double height = aspectRatioMap.get("height") != null ? Double.parseDouble(aspectRatioMap.get("height").toString()) : null;
        if (width == null || height == null) {
            return null;
        }
        return new AspectRatio(width, height);
    }
    //#endregion
}
