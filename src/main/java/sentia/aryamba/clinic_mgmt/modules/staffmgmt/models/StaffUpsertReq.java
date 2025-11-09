package sentia.aryamba.clinic_mgmt.modules.staffmgmt.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.apache.commons.lang3.StringUtils;
import sentia.aryamba.clinic_mgmt.modules.commons.entities.Gender;

import java.time.LocalDate;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class StaffUpsertReq {
    // For update operations
    private Long id;

    private Long roleId;

    private String username;
    private String firstName;
    private String lastName;

    private String email;
    private String phone;

    private Gender gender;
    private Boolean showProfilePicture;

    // Password only applied if non-blank on update; required on create
    private String password;
    private DoctorDetails doctorDetails;

    // Doctor-only inputs
    @Getter
    @Setter
    @AllArgsConstructor
    @NoArgsConstructor
    public static class DoctorDetails {
        private String speciality;
        private String qualification;
        private String registrationNo;
        private LocalDate careerStartDate;
    }

    public void performBasicNormalization() {
        username = StringUtils.trimToNull(username);
        firstName = StringUtils.trimToNull(firstName);
        lastName = StringUtils.trimToNull(lastName);
        email = StringUtils.trimToNull(email);
        phone = StringUtils.trimToNull(phone);
        password = StringUtils.trimToNull(password);
        showProfilePicture = showProfilePicture != null ? showProfilePicture : Boolean.FALSE;
        if(doctorDetails != null) {
            doctorDetails.speciality = StringUtils.trimToNull(doctorDetails.speciality);
            doctorDetails.qualification = StringUtils.trimToNull(doctorDetails.qualification);
            doctorDetails.registrationNo = StringUtils.trimToNull(doctorDetails.registrationNo);
        }
    }

}
