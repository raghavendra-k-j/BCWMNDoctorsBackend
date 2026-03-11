package sentia.aryamba.clinic_mgmt.modules.authentication.notification.models;

import lombok.Getter;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.notification.aop.EmailParam;
import sentia.aryamba.clinic_mgmt.modules.notification.aop.NestedNotificationObject;
import sentia.aryamba.clinic_mgmt.modules.notification.models.NotificationBaseDto;

/**
 * DTO for email verification notification.
 * Template: account-setup-email-verification
 */
@Setter
@Getter
public class EmailVerificationDto {

    @NestedNotificationObject
    private NotificationBaseDto base;
    
    @EmailParam
    private String fullName;
    
    @EmailParam
    private String verificationCode;
    
    @EmailParam
    private Integer expiresInMinutes;
}
