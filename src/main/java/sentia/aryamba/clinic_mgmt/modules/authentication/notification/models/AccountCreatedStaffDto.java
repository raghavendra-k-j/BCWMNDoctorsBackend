package sentia.aryamba.clinic_mgmt.modules.authentication.notification.models;

import lombok.Getter;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.notification.aop.EmailParam;
import sentia.aryamba.clinic_mgmt.modules.notification.aop.NestedNotificationObject;
import sentia.aryamba.clinic_mgmt.modules.notification.models.NotificationBaseDto;

/**
 * DTO for "Account Created" notification sent to staff members.
 * Code Review: COMPLETED
 */
@Setter
@Getter
public class AccountCreatedStaffDto {
    @NestedNotificationObject
    private NotificationBaseDto base;

    @EmailParam
    private String staffFullName;

    @EmailParam
    private String loginLink;
}
