package sentia.aryamba.clinic_mgmt.modules.appointments.notification.models;

import lombok.Getter;
import lombok.Setter;

/**
 * DTO for appointment created/payment pending notification for patients.
 * Template: appt-created-patient
 */
@Setter
@Getter
public class ApptCreatedPatientDto {

    private ApptNotificationDtoBase appt;
    private String consultationFee;
    private Integer holdExpiresMinutes;
    private String holdExpiresDateTime;
    private String paymentLink;
}
