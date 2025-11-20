package sentia.aryamba.clinic_mgmt.modules.appointment.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class CreateApptReq {

    private Long patientId;
    private Long doctorId;
    private Long slotId;

    private String consultationType;
    private String reason;
    private String symptoms;

}
