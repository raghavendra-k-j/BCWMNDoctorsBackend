package sentia.aryamba.clinic_mgmt.modules.authentication.notification.models;

import lombok.Getter;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.notification.models.BaseNotificationDto;

/**
 * DTO for email verification notification.
 * Template: account-setup-email-verification
 */
@Setter
@Getter
public class EmailVerificationDto {

    private BaseNotificationDto base;
    private String fullName;
    private String verificationCode;
    private String verificationLink;
    private Integer expiresInMinutes;
}
