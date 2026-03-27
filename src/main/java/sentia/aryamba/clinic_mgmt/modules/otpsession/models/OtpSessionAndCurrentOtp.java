package sentia.aryamba.clinic_mgmt.modules.otpsession.models;

import sentia.aryamba.clinic_mgmt.modules.otpsession.entities.OtpCodeEntity;
import sentia.aryamba.clinic_mgmt.modules.otpsession.entities.OtpSessionEntity;

/**
 * Bundles an OTP session with its current OTP code entity.
 */
public record OtpSessionAndCurrentOtp(OtpSessionEntity otpSession, OtpCodeEntity otpCode) {
}
