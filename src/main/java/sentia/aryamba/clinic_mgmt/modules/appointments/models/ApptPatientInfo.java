package sentia.aryamba.clinic_mgmt.modules.appointments.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class ApptPatientInfo {
    private Long patientId;
    private String hospitalNo;
    private String name;
    private String profilePictureUrl;
    private String phone;
    private String email;
}
