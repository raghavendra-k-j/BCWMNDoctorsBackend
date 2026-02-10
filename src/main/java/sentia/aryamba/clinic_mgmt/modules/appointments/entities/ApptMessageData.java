package sentia.aryamba.clinic_mgmt.modules.appointments.entities;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.message_builder.MessageTemplateData;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@Data
public class ApptMessageData extends MessageTemplateData {
    public String patientName;
    public String doctorName;
    public LocalDate apptDate;
    public String apptTime;
    public String meetingLink;
    public String patientPhone;
    public String patientWhatsappPhoneno;
    public BigDecimal paymentAmount;
    public String paymentUrl;
    public String oldApptDateTime;
    public String rescheduledDateTime;

    public String newdoctorName;
    public LocalDate newapptDate;
    public String newapptTime;
}
