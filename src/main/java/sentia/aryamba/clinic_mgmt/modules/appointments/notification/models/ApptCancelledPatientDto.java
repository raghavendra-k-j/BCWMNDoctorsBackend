package sentia.aryamba.clinic_mgmt.modules.appointments.notification.models;

import lombok.Getter;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.notification.aop.EmailParam;
import sentia.aryamba.clinic_mgmt.modules.notification.aop.NestedNotificationObject;

/**
 * DTO for appointment cancelled notification for patients.
 * Template: appt-cancelled-patient
 */
@Setter
@Getter
public class ApptCancelledPatientDto {

    @NestedNotificationObject
    private ApptBaseNotificationDto baseNotificationDto;

    @EmailParam
    private Boolean isAutoCancelled;

    @EmailParam
    private String cancelledByUserType;

    @EmailParam
    private String cancellationReason;

    @EmailParam
    private Boolean isPaymentReceived;
}
