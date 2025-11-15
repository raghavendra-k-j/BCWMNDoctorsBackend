package sentia.aryamba.clinic_mgmt.modules.appointments.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class ApptDoctorInfo {
    private Long doctorId;
    private String firstName;
    private String lastName;
    private String profilePictureUrl;
    private Boolean showProfilePicture;
    private String email;
    private String phone;
    private String speciality;
}
