package sentia.aryamba.clinic_mgmt.modules.appointments.notification.models;

import lombok.Getter;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.notification.aop.NestedNotificationObject;

/**
 * DTO for appointment expired notification for patients.
 * Template: appt-expired-patient
 * Code Review: COMPLETED
 */
@Setter
@Getter
public class ApptExpiredPatientDto {

    @NestedNotificationObject
    private ApptBaseNotificationDto baseNotificationDto;

}
