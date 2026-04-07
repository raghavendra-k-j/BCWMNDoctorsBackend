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
 * File uploads (registration certificate and digital signature) are optional
 * if they already exist in the DoctorEntity.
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

    private MultipartFile registrationCertificate;

    private MultipartFile digitalSignature;
}