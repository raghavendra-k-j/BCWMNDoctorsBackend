package sentia.aryamba.clinic_mgmt.modules.appointments.notification.models;

import lombok.Getter;
import lombok.Setter;

/**
 * DTO for appointment cancelled notification for patients.
 * Template: appt-cancelled-patient
 */
@Setter
@Getter
public class ApptCancelledPatientDto {

    private ApptNotificationDtoBase appt;
    private Boolean isAutoCancelled;
    private Integer holdExpiresMinutes;
    private String cancelledByUserType;
    private String cancellationReason;
    private Boolean isFreeAppointment;
    private Boolean isPaymentReceived;
    private String refundPolicyUrl;
    private String bookNewLink;
}
