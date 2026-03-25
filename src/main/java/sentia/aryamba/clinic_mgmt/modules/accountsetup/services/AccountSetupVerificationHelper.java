package sentia.aryamba.clinic_mgmt.modules.accountsetup.services;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import sentia.aryamba.clinic_mgmt.modules.commons.services.UIDService;
import sentia.aryamba.clinic_mgmt.modules.otpsession.entities.OtpCodeEntity;
import sentia.aryamba.clinic_mgmt.modules.otpsession.entities.OtpSessionEntity;
import sentia.aryamba.clinic_mgmt.modules.otpsession.enums.OtpCodeStatus;
import sentia.aryamba.clinic_mgmt.modules.otpsession.enums.OtpDeliveryChannel;
import sentia.aryamba.clinic_mgmt.modules.otpsession.enums.OtpSessionStatus;
import sentia.aryamba.clinic_mgmt.modules.security.services.OtpGenerator;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AccountSetupVerificationHelper {


    private final UIDService uidService;
    private final OtpGenerator otpGenerator;
    private final AccountSetupConfigHelper accountSetupConfigHelper;


    /**
     * Resolves the Phone OTP delivery channel based on the user preference and configuration.
     * If userPreferredChannel is provided, it validates that it's a mobile channel and returns it.
     * If userPreferredChannel is null, it fetches the default phone verification channel from configuration
     * Code Review: COMPLETED
     */
    public OtpDeliveryChannel resolvePhoneOtpDeliveryChannel(
            @NotNull Long facilityId,
            @NotNull UserType userType,
            OtpDeliveryChannel userPreferredChannel
    ) {
        if (userPreferredChannel == null) {
            if (UserType.STAFF.equals(userType)) {
                return accountSetupConfigHelper.getStaffDefaultPhoneVerificationChannel(facilityId);
            } else if (UserType.PATIENT.equals(userType)) {
                return accountSetupConfigHelper.getPatientDefaultPhoneVerificationChannel(facilityId);
            } else {
                throw new IllegalArgumentException("Unsupported user type: " + userType);
            }
        }
        if (!userPreferredChannel.isMobileChannel()) {
            throw new IllegalArgumentException("Invalid OTP delivery channel for phone verification: " + userPreferredChannel);
        }
        return userPreferredChannel;
    }


    /**
     * Creates a new {@link OtpCodeEntity} for the given OTP session ID with a generated OTP code and expiry time.
     * Code Review: COMPLETED
     */
    public OtpCodeEntity createOtpEntity(
            @NotNull Long facilityId,
            @NotBlank String otpSessionId
    ) {
        int otpExpiryMinutes = accountSetupConfigHelper.getAccountSetupSessionExpiryMinutes(facilityId);
        OtpCodeEntity otpCodeEntity = new OtpCodeEntity();
        otpCodeEntity.setOtpCodeId(uidService.generateUID());
        otpCodeEntity.setOtpSessionId(otpSessionId);
        otpCodeEntity.setCode(otpGenerator.generateOtp());
        otpCodeEntity.setExpiresAt(LocalDateTime.now().plusMinutes(otpExpiryMinutes));
        otpCodeEntity.setStatus(OtpCodeStatus.SENT);
        return otpCodeEntity;
    }

    /**
     * Creates a new {@link OtpSessionEntity} with the provided details and validates the input parameters.
     */
    public OtpSessionEntity createOtpSessionEntity(
            @NotNull Long facilityId,
            String email, String phone,
            @NotBlank String ipAddress,
            @NotBlank String userAgent,
            OtpDeliveryChannel otpDeliveryChannel
    ) {
        // Both present — ambiguous, reject
        if (StringUtils.hasText(email) && StringUtils.hasText(phone)) {
            throw new IllegalArgumentException("Only one of email or phone must be provided, not both.");
        }

        // Neither present - reject
        if (!StringUtils.hasText(email) && !StringUtils.hasText(phone)) {
            throw new IllegalArgumentException("Either email or phone must be provided.");
        }

        // Channel vs contact mismatch
        if (otpDeliveryChannel == OtpDeliveryChannel.EMAIL && !StringUtils.hasText(email)) {
            throw new IllegalArgumentException("Delivery channel is EMAIL but no email address was provided.");
        }
        if (otpDeliveryChannel.isMobileChannel() && !StringUtils.hasText(phone)) {
            String error = String.format("Delivery channel is %s but no phone number was provided.", otpDeliveryChannel.getLabel());
            throw new IllegalArgumentException(error);
        }

        OtpSessionEntity otpSessionEntity = new OtpSessionEntity();
        otpSessionEntity.setOtpSessionId(uidService.generateUID());
        otpSessionEntity.setEmail(email);
        otpSessionEntity.setPhone(phone);
        otpSessionEntity.setOtpDeliveryChannel(otpDeliveryChannel);
        otpSessionEntity.setStatus(OtpSessionStatus.PENDING);
        int otpSessionExpiryMinutes = accountSetupConfigHelper.getAccountSetupSessionExpiryMinutes(facilityId);
        otpSessionEntity.setExpiresAt(LocalDateTime.now().plusMinutes(otpSessionExpiryMinutes));
        otpSessionEntity.setIpAddress(ipAddress);
        otpSessionEntity.setUserAgent(userAgent);
        return otpSessionEntity;
    }


    public void deliverOtpCode(OtpSessionEntity otpSessionEntity, OtpCodeEntity otpCodeEntity) {
        //TODO: Handle this
    }


}
