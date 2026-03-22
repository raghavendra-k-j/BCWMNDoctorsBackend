package sentia.aryamba.clinic_mgmt.modules.passwordreset.notification.models;

import lombok.Getter;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.notification.aop.EmailParam;
import sentia.aryamba.clinic_mgmt.modules.notification.aop.NestedNotificationObject;
import sentia.aryamba.clinic_mgmt.modules.notification.models.NotificationBaseDto;

/**
 * DTO for forgot password email notification.
 * Code Review: COMPLETED
 */
@Setter
@Getter
public class ForgotPasswordEmailDto {

    @NestedNotificationObject
    private NotificationBaseDto base;

    @EmailParam
    private String fullName;

    @EmailParam
    private String verificationCode;

    @EmailParam
    private Integer expiresInMinutes;
}
