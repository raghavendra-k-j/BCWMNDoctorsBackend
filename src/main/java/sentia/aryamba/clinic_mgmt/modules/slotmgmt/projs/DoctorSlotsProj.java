package sentia.aryamba.clinic_mgmt.modules.slotmgmt.projs;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class DoctorSlotsProj {
    private Long doctorId;
    private String salutation;
    private String firstName;
    private String lastName;
    private String profilePictureUrl;
    private Boolean showProfilePicture;
    private String specialization;
    private Integer yearsOfExperience;
    private String slotsJson;
}
