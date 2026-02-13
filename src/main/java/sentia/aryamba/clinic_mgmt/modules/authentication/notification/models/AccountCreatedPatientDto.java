package sentia.aryamba.clinic_mgmt.modules.authentication.notification.models;

import lombok.Getter;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.notification.models.BaseNotificationDto;

/**
 * DTO for account created notification for patients.
 * Template: account-created-patient
 */
@Setter
@Getter
public class AccountCreatedPatientDto {

    private BaseNotificationDto base;
    private String patientFullName;
    private String loginLink;
}
