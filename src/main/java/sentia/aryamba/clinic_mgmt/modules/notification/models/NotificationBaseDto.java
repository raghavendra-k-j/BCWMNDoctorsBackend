package sentia.aryamba.clinic_mgmt.modules.notification.models;

import lombok.Getter;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.notification.aop.EmailParam;

/**
 * Base DTO for all notification types.
 * Contains common fields used across all notifications
 * Code Review: COMPLETED
 */
@Setter
@Getter
public class NotificationBaseDto {

    @EmailParam
    private String facilityName;

    @EmailParam
    private String facilityWebsiteLabel; // Example: example.com

    @EmailParam
    private String facilityWebsiteLink; // Example: https://example.com

    @EmailParam
    private String supportEmailLabel; // Example: admin@example.com

    @EmailParam
    private String supportEmailLink; // Example: mailto:admin@example.com

    @EmailParam
    private String supportPhoneLabel; // Example: +91 987 654 3210

    @EmailParam
    private String supportPhoneLink; // Example: tel:+919876543210

    @EmailParam
    private Integer currentYear;
}
