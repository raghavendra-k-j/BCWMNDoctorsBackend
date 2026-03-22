package sentia.aryamba.clinic_mgmt.modules.passwordreset.notification.services;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.modules.notification.models.NotificationBaseDto;
import sentia.aryamba.clinic_mgmt.modules.notification.services.NotificationDtoHelper;
import sentia.aryamba.clinic_mgmt.modules.passwordreset.notification.models.ForgotPasswordEmailDto;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;

/**
 * Mapper service for building forgot password email notification DTOs.
 * Code Review: COMPLETED
 */
@Service
@RequiredArgsConstructor
@Validated
public class ForgotPasswordNotificationDtoMapper {

    private final NotificationDtoHelper notificationDtoHelper;

    /**
     * Builds the forgot password email notification DTO.
     * Code Review: COMPLETED
     */
    public ForgotPasswordEmailDto buildEmailDto(
            @NotNull String otp,
            @NotNull Integer otpValidityMinutes,
            @NotNull Long facilityId,
            StaffEntity staff,
            PatientEntity patient
    ) {
        ForgotPasswordEmailDto dto = new ForgotPasswordEmailDto();

        // Base Notification Data
        NotificationBaseDto notificationBaseDto = notificationDtoHelper.buildBaseDto(facilityId);
        dto.setBase(notificationBaseDto);

        // OTP Details
        dto.setVerificationCode(otp);
        dto.setExpiresInMinutes(otpValidityMinutes);

        // Full Name
        if (staff != null) {
            dto.setFullName(staff.getFullName());
        } else if (patient != null) {
            dto.setFullName(patient.getFullName());
        } else {
            throw new IllegalArgumentException("Staff or Patient must be provided");
        }

        return dto;
    }
}
