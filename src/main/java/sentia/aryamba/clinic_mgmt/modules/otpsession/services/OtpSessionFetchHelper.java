package sentia.aryamba.clinic_mgmt.modules.otpsession.services;

import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.modules.otpsession.entities.OtpCodeEntity;
import sentia.aryamba.clinic_mgmt.modules.otpsession.entities.OtpSessionEntity;
import sentia.aryamba.clinic_mgmt.modules.otpsession.exceptions.OtpCodeNotFoundException;
import sentia.aryamba.clinic_mgmt.modules.otpsession.exceptions.OtpSessionNotFoundException;
import sentia.aryamba.clinic_mgmt.modules.otpsession.models.OtpSessionAndCurrentOtp;
import sentia.aryamba.clinic_mgmt.modules.otpsession.repos.OtpCodeRepo;
import sentia.aryamba.clinic_mgmt.modules.otpsession.repos.OtpSessionRepo;

/**
 * Fetch helper for OTP session and its current OTP code.
 * Provides nullable fetch and strict require methods for callers.
 */
@Service
@RequiredArgsConstructor
@Validated
public class OtpSessionFetchHelper {

    private final OtpSessionRepo otpSessionRepo;
    private final OtpCodeRepo otpCodeRepo;

    /**
     * Fetches OTP session and its current OTP code in a nullable way.
     * Returns null when session or current OTP code cannot be resolved.
     */
    public OtpSessionAndCurrentOtp fetchOtpSessionAndCurrentOtp(@NotBlank String otpSessionId) {
        var otpSessionOpt = otpSessionRepo.findById(otpSessionId);
        if (otpSessionOpt.isEmpty()) {
            return null;
        }

        OtpSessionEntity otpSession = otpSessionOpt.get();
        String currentOtpCodeId = otpSession.getCurrentOtpCodeId();
        if (StringUtils.isBlank(currentOtpCodeId)) {
            return null;
        }

        var otpCodeOpt = otpCodeRepo.findById(currentOtpCodeId);
        return otpCodeOpt.map(otpCodeEntity -> new OtpSessionAndCurrentOtp(otpSession, otpCodeEntity)).orElse(null);
    }

    /**
     * Fetches OTP session and current OTP code only when the session is not expired.
     * Ignores OTP code expiry and validates only OTP session expiry status.
     */
    public OtpSessionAndCurrentOtp fetchNotExpiredOtpSessionAndCurrentOtp(@NotBlank String otpSessionId) {
        var otpSessionAndCurrentOtp = fetchOtpSessionAndCurrentOtp(otpSessionId);
        if (otpSessionAndCurrentOtp == null) {
            return null;
        }
        if (otpSessionAndCurrentOtp.otpSession().isExpiredNow()) {
            return null;
        }
        return otpSessionAndCurrentOtp;
    }

    /**
     * Fetches OTP session and current OTP code in strict mode.
     * Throws not-found exceptions when either session or code is unavailable.
     *
     * @throws OtpSessionNotFoundException when the OTP session is not found.
     * @throws OtpCodeNotFoundException    when current OTP code id is blank or code is not found.
     */
    public OtpSessionAndCurrentOtp requireOtpSessionAndCurrentOtp(@NotBlank String otpSessionId) {
        OtpSessionEntity otpSession = otpSessionRepo.findById(otpSessionId).orElseThrow(OtpSessionNotFoundException::new);

        String currentOtpCodeId = otpSession.getCurrentOtpCodeId();
        if (StringUtils.isBlank(currentOtpCodeId)) {
            throw new OtpCodeNotFoundException();
        }

        OtpCodeEntity otpCode = otpCodeRepo.findById(currentOtpCodeId).orElseThrow(OtpCodeNotFoundException::new);
        return new OtpSessionAndCurrentOtp(otpSession, otpCode);
    }
}