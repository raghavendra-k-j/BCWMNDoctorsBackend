package sentia.aryamba.clinic_mgmt.modules.slotmgmt.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class DoctorInfo {
    private Long doctorId;
    private String salutation;
    private String firstName;
    private String lastName;
    private String username;
    private String email;
    private String phone;
    private String profilePictureUrl;
    private Boolean showProfilePicture;
    private String speciality;
    private Integer yearsOfExperience;
}
