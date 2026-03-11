package sentia.aryamba.clinic_mgmt.modules.notification.models;

import lombok.Getter;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.notification.aop.EmailParam;

import java.util.List;

/**
 * Base DTO for all notification types.
 * Contains common fields used across all notifications
 * Code Review: COMPLETED
 */
@Setter
@Getter
public class NotificationBaseDto {


    /**
     * Example: "ABC Clinic"
     */
    @EmailParam
    private String facilityName;

    /**
     * Example: example.com
     */
    @EmailParam
    private String facilityWebsiteLabel; // Example: example.com


    /**
     * Example: https://example.com
     */
    @SuppressWarnings("JavadocLinkAsPlainText")
    @EmailParam
    private String facilityWebsiteLink;


    /**
     * Example: admin@gmail.com
     */
    @EmailParam
    private String supportEmailLabel;

    /**
     * Example: mailto:admin@example.com
     */
    @EmailParam
    private String supportEmailLink; // Example: mailto:admin@example.com


    /**
     * Example: +919876543210, +911234567890
     */
    @EmailParam
    private List<String> supportPhoneNumbers;


    /**
     * Example: 2026
     * Usually used in email footers for copyright year.
     */
    @EmailParam
    private Integer currentYear;
}