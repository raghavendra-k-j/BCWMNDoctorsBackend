package sentia.aryamba.clinic_mgmt.modules.appointments.models;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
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

    @JsonSerialize(using = ToStringSerializer.class)
    private Long apptId;
    private String apptCode;
    private String apptUid;
    private ApptStatus status;
    private ApptPatientInfo patientInfo;
    private ApptDoctorInfo doctorInfo;
    private ApptSlotInfo slotInfo;
    private ApptPaymentInfo paymentInfo;
    private String consultationType;
    private String reason;
    private String symptoms;
}


