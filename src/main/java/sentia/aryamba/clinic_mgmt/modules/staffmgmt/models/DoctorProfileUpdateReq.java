package sentia.aryamba.clinic_mgmt.modules.staffmgmt.models;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.core.validations.TrimmedSize;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.DoctorConst;

import java.time.LocalDate;

/**
 * Request DTO for updating doctor profile during onboarding or profile updates.
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class DoctorProfileUpdateReq {

    @NotBlank
    @TrimmedSize(max = DoctorConst.QUALIFICATION_MAX_LEN)
    private String qualification;

    @NotBlank
    @TrimmedSize(max = DoctorConst.SPECIALITY_MAX_LEN)
    private String speciality;

    @NotBlank
    @TrimmedSize(max = DoctorConst.REGISTRATION_NO_MAX_LEN)
    private String registrationNo;

    @NotNull
    private LocalDate careerStartDate;
}
