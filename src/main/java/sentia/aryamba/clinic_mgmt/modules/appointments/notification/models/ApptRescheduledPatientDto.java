package sentia.aryamba.clinic_mgmt.modules.appointments.notification.models;

import lombok.Getter;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.notification.aop.EmailParam;
import sentia.aryamba.clinic_mgmt.modules.notification.aop.NestedNotificationObject;

/**
 * DTO for appointment rescheduled notification for patients.
 * Template: appt-rescheduled-patient
 */
@Setter
@Getter
public class ApptRescheduledPatientDto {

    @NestedNotificationObject
    private ApptBaseNotificationDto appt;

    @EmailParam
    private String oldApptDate;

    @EmailParam
    private String oldApptTime;

    @EmailParam
    private String rescheduledByUserType;

    @EmailParam
    private String rescheduleReason;
}
