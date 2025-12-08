package sentia.aryamba.clinic_mgmt.modules.appointments.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptStatus;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class ApptDetails {
    private Long apptId;
    private String apptCode;
    private String apptUid;
    private ApptStatus status;

    private ApptPatientInfo patientInfo;
    private ApptDoctorInfo doctorInfo;
    private ApptSlotInfo slotInfo;
    private ApptPaymentInfo paymentInfo;
    private ApptMeetingDetails meetingDetails;

    private Integer consultationType;
    private String reason;
    private String symptoms;
}
