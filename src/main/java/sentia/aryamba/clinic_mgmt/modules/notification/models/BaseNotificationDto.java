package sentia.aryamba.clinic_mgmt.modules.notification.models;

import lombok.Getter;
import lombok.Setter;

/**
 * Base DTO for all notification types.
 * Contains common fields used across all email templates.
 * Use composition to include this in other DTOs.
 */
@Setter
@Getter
public class BaseNotificationDto {

    private String facilityName;
    private String facilityWebsiteUrl;
    private String supportEmail;
    private String supportEmailLink;
    private String supportPhone1;
    private String supportPhone1Link;
    private String supportText;
    private Integer currentYear;
    private String note;
    private String footerType;
}
