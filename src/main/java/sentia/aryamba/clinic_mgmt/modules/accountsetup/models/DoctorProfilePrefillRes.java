package sentia.aryamba.clinic_mgmt.modules.accountsetup.models;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import sentia.aryamba.clinic_mgmt.modules.commons.models.AspectRatio;

import java.time.LocalDate;
import java.util.List;

/**
 * Response DTO for pre-filling doctor profile data during account setup.
 * Contains existing data from DoctorEntity to pre-populate the form together with
 * the upload and field constraints needed by the account-setup doctor profile UI.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.ALWAYS)
public class DoctorProfilePrefillRes {
    private String qualification;
    private String speciality;
    private String registrationNo;
    private LocalDate careerStartDate;
    private Integer yearsOfExperience;
    private String registrationCertificateUrl;
    private String digitalSignatureUrl;
    private Integer qualificationMaxLength;
    private Integer specialityMaxLength;
    private Integer registrationNoMaxLength;
    private Long registrationCertificateMaxFileSizeInBytes;
    private List<String> registrationCertificateAllowedExtensions;
    private Long digitalSignatureMaxFileSizeInBytes;
    private List<String> digitalSignatureAllowedExtensions;
    private AspectRatio digitalSignatureAspectRatio;
}
