package sentia.aryamba.clinic_mgmt.modules.authentication.notification.models;

import lombok.Getter;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.notification.aop.EmailParam;
import sentia.aryamba.clinic_mgmt.modules.notification.aop.NestedNotificationObject;
import sentia.aryamba.clinic_mgmt.modules.notification.models.NotificationBaseDto;

/**
 * DTO for "Account Created" notification sent to patients.
 * Code Review: COMPLETED
 */
@Setter
@Getter
public class AccountCreatedPatientDto {
    @NestedNotificationObject
    private NotificationBaseDto base;

    @EmailParam
    private String patientId;

    @EmailParam
    private String patientFullName;

    @EmailParam
    private String loginLink;
}
