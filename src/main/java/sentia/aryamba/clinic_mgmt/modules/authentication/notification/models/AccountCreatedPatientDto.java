package sentia.aryamba.clinic_mgmt.modules.authentication.notification.models;

import lombok.Getter;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.notification.models.NotificationBaseDto;

/**
 * DTO for account created notification for patients.
 * Template: account-created-patient
 */
@Setter
@Getter
public class AccountCreatedPatientDto {

    private NotificationBaseDto base;
    private String patientFullName;
    private String loginLink;
}
