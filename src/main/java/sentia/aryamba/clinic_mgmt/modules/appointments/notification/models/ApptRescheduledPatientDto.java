package sentia.aryamba.clinic_mgmt.modules.appointments.notification.models;

import lombok.Getter;
import lombok.Setter;

/**
 * DTO for appointment rescheduled notification for patients.
 * Template: appt-rescheduled-patient
 */
@Setter
@Getter
public class ApptRescheduledPatientDto {

    private ApptNotificationDtoBase appt;
    private String newApptDate;
    private String newApptTime;
    private String oldApptDate;
    private String oldApptTime;
    private String rescheduledByUserType;
    private String rescheduleReason;
}
