package sentia.aryamba.clinic_mgmt.modules.accountsetup.models;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;
import sentia.aryamba.clinic_mgmt.core.validations.TrimmedSize;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.DoctorConst;

import java.time.LocalDate;

/**
 * Request DTO for doctor profile setup during account setup.
 * Includes both form fields and mandatory file uploads.
 */
@Getter
@Setter
public class DoctorProfileSetupRequest {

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

    @NotNull
    private MultipartFile registrationCertificate;

    @NotNull
    private MultipartFile digitalSignature;
}