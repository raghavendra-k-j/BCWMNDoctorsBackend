package sentia.aryamba.clinic_mgmt.modules.appointments.notification.models;

import lombok.Getter;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.notification.models.BaseNotificationDto;

/**
 * Base DTO for all appointment-related notifications.
 * Contains common fields used across all appointment email templates.
 * Use composition to include this in other DTOs.
 */
@Setter
@Getter
public class ApptNotificationDtoBase {
    private BaseNotificationDto base;
    private String apptId;
    private String patientFullName;
    private String doctorFullName;
    private String doctorSpecialization;
    private String apptDate;
    private String apptTime;
    private String apptLink;
    private String joinMeetingLink;
}
