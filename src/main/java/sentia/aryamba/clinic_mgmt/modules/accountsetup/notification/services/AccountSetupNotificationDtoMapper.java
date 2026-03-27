package sentia.aryamba.clinic_mgmt.modules.accountsetup.notification.services;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.notification.models.AccountSetupEmailOtpDto;
import sentia.aryamba.clinic_mgmt.modules.notification.services.NotificationDtoHelper;

/**
 * Mapper service for building account setup email notification DTOs.
 * Code Review: COMPLETED
 */
@Service
@RequiredArgsConstructor
@Validated
public class AccountSetupNotificationDtoMapper {

    private final NotificationDtoHelper notificationDtoHelper;

    /**
     * Builds the account setup email OTP notification DTO.
     * Code Review: COMPLETED
     */
    public AccountSetupEmailOtpDto buildEmailDto(
            @NotBlank String otp,
            @NotNull Integer otpValidityMinutes,
            @NotNull Long facilityId,
            @NotBlank String fullName
    ) {
        AccountSetupEmailOtpDto dto = new AccountSetupEmailOtpDto();

        // Base Notification Data
        dto.setBase(notificationDtoHelper.buildBaseDto(facilityId));

        // OTP Details
        dto.setVerificationCode(otp);
        dto.setExpiresInMinutes(otpValidityMinutes);
        dto.setFullName(fullName);

        return dto;
    }
}
