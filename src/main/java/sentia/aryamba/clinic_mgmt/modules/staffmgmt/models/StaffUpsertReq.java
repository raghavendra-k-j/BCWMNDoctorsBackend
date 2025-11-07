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

    // Doctor-only inputs
    private String doctorSpeciality;
    private String doctorQualification;
    private String doctorRegistrationNo;
    private LocalDate doctorCareerStartDate;
    private LocalDate doctorJoinDate;

    public void performBasicNormalization() {
        this.username = StringUtils.trimToNull(this.username);
        this.firstName = StringUtils.trimToNull(this.firstName);
        this.lastName = StringUtils.trimToNull(this.lastName);
        this.email = StringUtils.trimToNull(this.email);
        this.phone = StringUtils.trimToNull(this.phone);
        this.password = StringUtils.trimToNull(this.password);
        this.showProfilePicture = this.showProfilePicture != null ? this.showProfilePicture : Boolean.FALSE;
        this.doctorSpeciality = StringUtils.trimToNull(this.doctorSpeciality);
        this.doctorQualification = StringUtils.trimToNull(this.doctorQualification);
        this.doctorRegistrationNo = StringUtils.trimToNull(this.doctorRegistrationNo);
    }

}
