package sentia.aryamba.clinic_mgmt.modules.appointments.notification.models;

import lombok.Getter;
import lombok.Setter;

/**
 * DTO for appointment confirmed notification for patients.
 * Template: appt-confirmed-patient
 */
@Setter
@Getter
public class ApptConfirmedPatientDto {

    private ApptNotificationDtoBase appt;
    private String consultationFee;
    private Boolean isPaymentRequired;
    private String paymentTransactionId;
}
