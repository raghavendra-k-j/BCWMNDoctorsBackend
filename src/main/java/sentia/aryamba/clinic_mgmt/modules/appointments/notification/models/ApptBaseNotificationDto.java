package sentia.aryamba.clinic_mgmt.modules.appointments.notification.models;

import lombok.Getter;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.notification.aop.EmailParam;
import sentia.aryamba.clinic_mgmt.modules.notification.aop.NestedNotificationObject;
import sentia.aryamba.clinic_mgmt.modules.notification.models.NotificationBaseDto;

import java.math.BigDecimal;

/**
 * Base DTO for all appointment-related notifications.
 * Code Review: COMPLETED
 */
@Setter
@Getter
public class ApptBaseNotificationDto {

    @NestedNotificationObject
    private NotificationBaseDto base;

    @EmailParam
    private String apptId;

    @EmailParam
    private String patientFullName;

    @EmailParam
    private String doctorFullName;

    @EmailParam
    private String doctorSpecialization;

    @EmailParam
    private String apptDate; //Formatted Date(Without time)

    @EmailParam
    private String apptTime; //Formatted Time(Without date)

    // Hold expiration fields (nullable, used for created-patient notification)
    @EmailParam
    private Integer holdExpiresMinutes;

    @EmailParam
    private String holdExpiresDateTime;

    // Payment Information
    @EmailParam
    private Boolean isFreeAppointment;

    @EmailParam
    private BigDecimal totalAmount;

    @EmailParam
    private String totalAmountDisplay;

    // Payment transaction ID (nullable, used for confirmed notifications)
    @EmailParam
    private String paymentTransactionId;

    @EmailParam
    private String paymentLink;

    @EmailParam
    private String patientApptLink;

    @EmailParam
    private String staffApptLink;

    @EmailParam
    private String patientJoinMeetingLink;

    @EmailParam
    private String staffJoinMeetingLink;

    @EmailParam
    private String patientReportsLink;

    @EmailParam
    private String staffReportsLink;

    @EmailParam
    private String patientNewApptLink;

    @EmailParam
    private String staffNewApptLink;

}
