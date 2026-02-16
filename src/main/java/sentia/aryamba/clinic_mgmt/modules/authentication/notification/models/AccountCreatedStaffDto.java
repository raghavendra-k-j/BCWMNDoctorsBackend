package sentia.aryamba.clinic_mgmt.modules.authentication.notification.models;

import lombok.Getter;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.notification.models.NotificationBaseDto;

/**
 * DTO for account created notification for staff.
 * Template: account-created-staff
 */
@Setter
@Getter
public class AccountCreatedStaffDto {

    private NotificationBaseDto base;
    private String staffFullName;
    private String loginLink;
}
