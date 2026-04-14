package sentia.aryamba.clinic_mgmt.modules.session.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.commons.models.AspectRatio;
import sentia.aryamba.clinic_mgmt.modules.configmgmt.services.ConfigService;
import sentia.aryamba.clinic_mgmt.modules.session.constants.IDAKeys;
import sentia.aryamba.clinic_mgmt.modules.verification.models.VerificationBackoffPolicy;
import sentia.aryamba.clinic_mgmt.modules.verification.models.VerificationRateLimitPolicy;

import java.util.Map;
import java.util.Optional;


/**
 * Service for managing Identity (Onboarding/Setup) and Access (Auth/Recovery) configurations.
 */
@Service
@RequiredArgsConstructor
public class IDAConfigHelper {

    private final ConfigService configService;

    public AspectRatio getDoctorSignatureAspectRatio(Long facilityId) {
        var aspectRatio = getAspectRatio(facilityId, IDAKeys.DOCTOR_SIGNATURE_ASPECT_RATIO);
        return aspectRatio != null ? aspectRatio : new AspectRatio(3.0, 1.0);
    }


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
}
