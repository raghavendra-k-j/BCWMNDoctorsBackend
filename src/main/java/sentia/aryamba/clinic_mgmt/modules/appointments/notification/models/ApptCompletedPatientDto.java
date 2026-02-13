package sentia.aryamba.clinic_mgmt.modules.appointments.notification.models;

import lombok.Getter;
import lombok.Setter;

/**
 * DTO for appointment completed notification for patients.
 * Template: appt-completed-patient
 */
@Setter
@Getter
public class ApptCompletedPatientDto {
    private ApptNotificationDtoBase appt;
}
