package sentia.aryamba.clinic_mgmt.modules.staffmgmt.models;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.constants.EntityConst;
import sentia.aryamba.clinic_mgmt.core.validations.TrimmedSize;
import sentia.aryamba.clinic_mgmt.modules.commons.entities.Gender;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.DoctorConst;

import java.time.LocalDate;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class StaffUpsertReq {

    // For update operations
    @JsonIgnore
    @Schema(hidden = true)
    private Long staffId;

    @NotNull
    private Long roleId;

    @NotBlank
    @TrimmedSize(min = EntityConst.USERNAME_MIN_LEN, max = EntityConst.USERNAME_MAX_LEN)
    private String username;

    @NotBlank
    @TrimmedSize(min = EntityConst.PERSON_NAME_PART_MIN_LEN, max = EntityConst.PERSON_NAME_PART_MAX_LEN)
    private String firstName;

    @TrimmedSize(min = EntityConst.PERSON_NAME_PART_MIN_LEN, max = EntityConst.PERSON_NAME_PART_MAX_LEN)
    private String lastName;

    @NotBlank
    @Email
    @TrimmedSize(min = EntityConst.EMAIL_MIN_LEN, max = EntityConst.EMAIL_MAX_LEN)
    private String email;

    @TrimmedSize(min = EntityConst.PHONE_MIN_LEN, max = EntityConst.PHONE_MAX_LEN)
    private String phone;

    @NotNull
    private Gender gender;

    private Boolean showProfilePicture;

    // Password only applied if non-blank on update; required on create
    @TrimmedSize(min = EntityConst.PASSWORD_MIN_LEN, max = EntityConst.PASSWORD_MAX_LEN)
    private String password;

    @Valid
    private DoctorDetails doctorDetails;

    // Doctor-only inputs
    @Getter
    @Setter
    @AllArgsConstructor
    @NoArgsConstructor
    public static class DoctorDetails {

        @TrimmedSize(max = DoctorConst.SPECIALITY_MAX_LEN)
        private String speciality;

        @TrimmedSize(max = DoctorConst.QUALIFICATION_MAX_LEN)
        private String qualification;

        @TrimmedSize(max = DoctorConst.REGISTRATION_NO_MAX_LEN)
        private String registrationNo;

        private LocalDate careerStartDate;
    }
}
